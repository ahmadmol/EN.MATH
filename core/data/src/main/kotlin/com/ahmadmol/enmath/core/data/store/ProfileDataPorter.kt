package com.ahmadmol.enmath.core.data.store

import androidx.room3.withWriteTransaction
import com.ahmadmol.enmath.core.common.Clock
import com.ahmadmol.enmath.core.data.db.DeletedProfileEntity
import com.ahmadmol.enmath.core.data.db.EnMathDatabase
import com.ahmadmol.enmath.core.data.db.FocusSessionEntity
import com.ahmadmol.enmath.core.data.db.LearningEventEntity
import com.ahmadmol.enmath.core.data.db.LegacyDocumentEntity
import com.ahmadmol.enmath.core.data.db.OutboxEntity
import com.ahmadmol.enmath.core.data.db.PlannerTaskEntity
import com.ahmadmol.enmath.core.data.db.ProfileEntity
import com.ahmadmol.enmath.core.data.db.SessionDraftEntity
import com.ahmadmol.enmath.core.data.db.SessionStateEntity
import com.ahmadmol.enmath.core.data.db.SkillStateEntity
import com.ahmadmol.enmath.core.data.db.SolverHistoryEntity
import com.ahmadmol.enmath.core.localgems.GemAccount
import com.ahmadmol.enmath.core.localgems.GemsLedger
import com.ahmadmol.enmath.core.model.StudyStage
import com.ahmadmol.enmath.core.model.store.NewerDataReadOnlyException
import com.ahmadmol.enmath.core.model.store.ProfileId
import java.util.UUID
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/** Releases a persisted SAF grant. Android: `ContentResolver.releasePersistableUriPermission`. */
fun interface UriPermissions {
    fun release(uri: String)
}

/** Removes the legacy (pre-Room) copy of a deleted profile. Supplied by :app, which owns those files. */
fun interface LegacyProfileEraser {
    fun erase(profileId: String)
}

/** What a deletion will remove; shown to the student before the second confirmation. */
data class DeletionSummary(val displayName: String, val events: Int, val tasks: Int, val files: Int, val gems: Int?)

/** Step 1 of 2. Only [ProfileDataPorter.confirmDeletion] with this exact object deletes anything. */
class DeletionRequest internal constructor(val profileId: ProfileId, val summary: DeletionSummary, internal val token: String)

/**
 * Export, import and delete of one profile (E02 step 8, ARCHITECTURE_PLAN 4.3, AC-E02-05).
 *
 * - Export: readable JSON (written by the UI to a SAF document). Gems are included for the student to see.
 * - Import: always creates a new profile id. Gems are never imported (R-PRD-06: no granted gems), and SAF
 *   files are not, because their grants belong to the device that exported them.
 * - Delete: two steps. Removes the Room rows (cascade), releases every persisted SAF grant, deletes the gems
 *   account and the legacy copy, and leaves a tombstone so the importer never re-creates the profile.
 */
class ProfileDataPorter internal constructor(
    private val db: EnMathDatabase,
    private val gems: GemsLedger,
    private val uris: UriPermissions,
    private val legacy: LegacyProfileEraser,
    private val clock: Clock,
    private val io: CoroutineDispatcher
) {
    private val pending = mutableMapOf<String, String>()

    suspend fun export(profileId: ProfileId): String = withContext(io) {
        val p = profileId.value
        val profile = requireNotNull(db.profiles().byId(p)) { "Unknown profile" }
        val state = db.state()
        JSONObject()
            .put("format", FORMAT).put("version", VERSION).put("exportedAt", clock.nowMillis())
            .put(
                "profile",
                JSONObject().put("id", profile.id).put("stage", profile.stage).put("displayName", profile.displayName)
                    .put("companionId", profile.companionId ?: JSONObject.NULL).put("isGuest", profile.isGuest)
                    .put("createdAt", profile.createdAt)
            )
            .put(
                "events",
                rows(db.events().events(p)) {
                    JSONObject().put("commandId", it.commandId).put("type", it.type).put("payload", it.payload)
                        .put("contentVersion", it.contentVersion).put("occurredAt", it.occurredAt)
                }
            )
            .put(
                "skills",
                rows(state.skills(p)) {
                    JSONObject().put("skillId", it.skillId).put("theta", it.theta).put("masteryLevel", it.masteryLevel)
                        .put("fsrsStability", it.fsrsStability ?: JSONObject.NULL).put(
                            "fsrsDifficulty",
                            it.fsrsDifficulty ?: JSONObject.NULL
                        )
                        .put("dueAt", it.dueAt ?: JSONObject.NULL).put("lastReviewedAt", it.lastReviewedAt ?: JSONObject.NULL)
                }
            )
            .put(
                "drafts",
                rows(state.drafts(p)) {
                    JSONObject().put("sessionId", it.sessionId).put("stationId", it.stationId).put("cursor", it.cursor)
                        .put("answersJson", it.answersJson).put("updatedAt", it.updatedAt)
                }
            )
            .put("tasks", rows(state.tasks(p)) { JSONObject(it.json).put("_profileTask", it.taskId) })
            .put("focus", rows(state.focus(p)) { JSONObject(it.json) })
            .put(
                "solver",
                rows(state.solver(p)) {
                    JSONObject().put("id", it.id).put("expression", it.expression).put("type", it.type)
                        .put("savedAt", it.savedAt).put("bookmarked", it.bookmarked)
                }
            )
            .put("files", rows(state.files(p)) { JSONObject(it.json) })
            .put(
                "legacyDocuments",
                rows(db.migration().documents(p)) {
                    JSONObject().put("sourceKey", it.sourceKey).put("family", it.family).put("schemaVersion", it.schemaVersion)
                        .put("json", it.json).put("status", it.status)
                }
            )
            .put("gems", profile.gemsOwner()?.let { gems.account(it) }?.let(::gemsJson) ?: JSONObject.NULL)
            .toString(2)
    }

    /** Imports an exported file as a new, inactive profile and returns its id. */
    suspend fun import(json: String): ProfileId = withContext(io) {
        val o = JSONObject(json)
        require(o.optString("format") == FORMAT) { "Not an EN.MATH profile export" }
        val version = o.optInt("version", 0)
        if (version > VERSION) throw NewerDataReadOnlyException("Profile export", version, VERSION)
        require(version >= 1) { "Unknown export version" }
        val source = o.getJSONObject("profile")
        val stage = StudyStage.valueOf(source.getString("stage"))
        val id = UUID.randomUUID().toString()
        db.withWriteTransaction {
            db.profiles().upsert(
                ProfileEntity(
                    id, stage.name, source.optString("displayName").ifBlank { "Imported student" },
                    source.optString("companionId").takeIf { !source.isNull("companionId") && it.isNotEmpty() },
                    false, clock.nowMillis(), 0, null, null
                )
            )
            o.objects("events").forEach { e ->
                val eventId = db.events().insert(
                    LearningEventEntity(
                        profileId = id,
                        type = e.getString("type"),
                        payload = e.getString("payload"),
                        contentVersion = e.optString("contentVersion"),
                        occurredAt = e.optLong("occurredAt"),
                        commandId = e.getString("commandId")
                    )
                )
                db.events().enqueue(OutboxEntity(eventId, "PENDING"))
            }
            RoomLearningEventStore.rebuildUnchecked(db, id)
            o.objects("skills").forEach { s ->
                db.state().upsertSkill(
                    SkillStateEntity(
                        id,
                        s.getString("skillId"),
                        s.getDouble("theta"),
                        s.getInt("masteryLevel"),
                        s.doubleOrNull("fsrsStability"),
                        s.doubleOrNull("fsrsDifficulty"),
                        s.longOrNull("dueAt"),
                        s.longOrNull("lastReviewedAt")
                    )
                )
            }
            o.objects("drafts").forEach { d ->
                db.state().upsertDraft(
                    SessionDraftEntity(
                        id,
                        d.getString("sessionId"),
                        d.getString("stationId"),
                        d.optInt("cursor"),
                        d.getString("answersJson"),
                        d.optLong("updatedAt")
                    )
                )
            }
            o.objects("tasks").forEach { t ->
                val taskId = t.getString("_profileTask")
                t.remove("_profileTask")
                db.state().upsertTask(
                    PlannerTaskEntity(
                        id, taskId, t.optString("title"), t.optString("period"), t.optLong("start"), t.optString("mode"),
                        t.optInt("target"), t.optInt("minutes"), t.optInt("done"), t.optInt("spent"), t.optBoolean("closed"), t.toString()
                    )
                )
            }
            o.objects("focus").forEach { s ->
                db.state().upsertFocus(
                    FocusSessionEntity(
                        id,
                        s.getString("id"),
                        s.optString("status"),
                        s.optLong("plannedFocusMs"),
                        s.optLong("accumulatedFocusMs"),
                        s.optLong("createdAtWall"),
                        s.longOrNull("finishedAtWall"),
                        s.toString()
                    )
                )
            }
            o.objects("solver").forEach { h ->
                db.state().upsertSolver(
                    SolverHistoryEntity(
                        id,
                        h.getString("id"),
                        h.getString("expression"),
                        h.optString("type"),
                        h.optLong("savedAt"),
                        h.optBoolean("bookmarked")
                    )
                )
            }
            o.objects("legacyDocuments").forEach { d ->
                val raw = d.getString("json")
                db.migration().upsertDocument(
                    LegacyDocumentEntity(
                        id,
                        d.getString("sourceKey"),
                        d.optString("family"),
                        d.optInt("schemaVersion"),
                        raw,
                        com.ahmadmol.enmath.core.data.legacy.sha256(raw),
                        d.optString("status")
                    )
                )
            }
        }
        ProfileId(id)
    }

    suspend fun requestDeletion(profileId: ProfileId): DeletionRequest = withContext(io) {
        val p = profileId.value
        val profile = requireNotNull(db.profiles().byId(p)) { "Unknown profile" }
        val summary = DeletionSummary(
            profile.displayName,
            db.events().events(p).size,
            db.state().tasks(p).size,
            db.state().files(p).size,
            profile.gemsOwner()?.let { gems.account(it) }?.balance
        )
        val token = UUID.randomUUID().toString()
        synchronized(pending) { pending[p] = token }
        DeletionRequest(profileId, summary, token)
    }

    /** Step 2 of 2. Throws unless [request] is the latest one issued for its profile; each request works once. */
    suspend fun confirmDeletion(request: DeletionRequest) = withContext(io) {
        val p = request.profileId.value
        synchronized(pending) {
            require(pending[p] == request.token) { "Deletion was not requested or was already used" }
            pending.remove(p)
        }
        val profile = requireNotNull(db.profiles().byId(p)) { "Unknown profile" }
        db.state().files(p).forEach { file -> runCatching { uris.release(file.uri) } }
        profile.gemsOwner()?.let { owner -> if (gems.account(owner) != null) gems.deleteAccount(owner) }
        legacy.erase(p)
        db.withWriteTransaction {
            db.migration().markDeleted(DeletedProfileEntity(p, clock.nowMillis()))
            val session = db.profiles().session()
            if (session?.activeProfileId ==
                p
            ) {
                db.profiles().setSession(SessionStateEntity(activeProfileId = null, epoch = session.epoch + 1))
            }
            db.profiles().delete(p)
        }
    }

    private fun ProfileEntity.gemsOwner(): String? = if (isGuest) null else legacyWalletKey ?: id

    private fun <T> rows(list: List<T>, map: (T) -> JSONObject) = JSONArray(list.map(map))

    private fun JSONObject.objects(key: String): List<JSONObject> = optJSONArray(key)?.let { a ->
        (0 until a.length()).map(a::getJSONObject)
    }.orEmpty()

    private fun JSONObject.longOrNull(key: String): Long? = if (has(key) && !isNull(key)) optLong(key) else null

    private fun JSONObject.doubleOrNull(key: String): Double? = if (has(key) && !isNull(key)) optDouble(key) else null

    private fun gemsJson(a: GemAccount) = JSONObject().put("owner", a.owner).put("activatedAt", a.activatedAt).put("balance", a.balance)
        .put(
            "rewards",
            JSONArray(
                a.rewards.map {
                    JSONObject().put("key", it.key).put("kind", it.kind.name).put("units", it.units).put("at", it.at)
                }
            )
        )
        .put("unlocks", JSONArray(a.unlocks.map { JSONObject().put("item", it.itemId).put("price", it.price).put("at", it.at) }))

    companion object {
        const val FORMAT = "enmath-profile-export"
        const val VERSION = 1
    }
}
