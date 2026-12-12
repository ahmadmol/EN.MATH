package com.ahmadmol.enmath.core.data.legacy

import androidx.room3.withWriteTransaction
import com.ahmadmol.enmath.core.common.Clock
import com.ahmadmol.enmath.core.data.db.EnMathDatabase
import com.ahmadmol.enmath.core.data.db.LegacyDocumentEntity
import com.ahmadmol.enmath.core.data.db.LegacyQuarantineEntity
import com.ahmadmol.enmath.core.data.db.MigrationJournalEntity
import com.ahmadmol.enmath.core.data.db.ProfileEntity
import com.ahmadmol.enmath.core.data.db.SessionStateEntity
import com.ahmadmol.enmath.core.data.store.RoomLearningEventStore
import com.ahmadmol.enmath.core.model.Language
import com.ahmadmol.enmath.core.model.StudyStage
import com.ahmadmol.enmath.core.model.ThemeMode
import com.ahmadmol.enmath.core.model.store.SettingsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Outcome of one [LegacyImporter.run]; also the source of MIGRATION_REPORT.md. */
data class ImportReport(
    val imported: List<String> = emptyList(),
    val unchanged: List<String> = emptyList(),
    val skippedDeleted: List<String> = emptyList(),
    /** sourceKey -> NEWER_READ_ONLY / CORRUPT_PRESERVED, for documents that were preserved but not interpreted. */
    val preserved: Map<String, String> = emptyMap(),
    val quarantined: List<String> = emptyList(),
    val registryStatus: String = "OK"
)

/**
 * LegacyImporter (E02 step 4, ARCHITECTURE_PLAN 4.2).
 *
 * - Reads every legacy SharedPreferences family through [LegacySource] (no write path exists).
 * - Writes each profile in one Room transaction and records `migration_journal(unit, sourceHash, status)`.
 *   A process death mid-import rolls back that profile only; the next run redoes it, never twice (resumable).
 * - Never deletes or changes the source. Until each screen moves to Room (I-scripts) the legacy files stay
 *   the source of truth, so a profile whose files changed since the last run is re-imported (mirror refresh).
 * - Pre-profile data with unproven ownership goes to `legacy_quarantine`; nothing of it is imported.
 * - Gems are not copied: the SQLite ledger stays where it is behind GemsLedger (D-006 phase 1).
 */
class LegacyImporter internal constructor(
    private val db: EnMathDatabase,
    private val source: LegacySource,
    private val settings: SettingsRepository,
    private val clock: Clock,
    private val io: CoroutineDispatcher,
    /** Test seam for fault injection (process death between steps). Production passes a no-op. */
    private val checkpoint: (String) -> Unit = {}
) {
    suspend fun run(onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }): ImportReport = withContext(io) {
        val names = source.names()
        val registryRaw = source.read(REGISTRY)["registry"] as? String
        val registry = registryRaw?.let { parse(it, owner = "") }
        val (profiles, registryStatus) = when (registry) {
            null -> emptyList<LegacyProfile>() to "ABSENT"
            is Parsed.Ok -> runCatching { LegacyMappers.profiles(registry.doc) }
                .fold({ it to "OK" }, { emptyList<LegacyProfile>() to "CORRUPT_PRESERVED" })
            is Parsed.Newer -> emptyList<LegacyProfile>() to "NEWER_READ_ONLY"
            is Parsed.Corrupt -> emptyList<LegacyProfile>() to "CORRUPT_PRESERVED"
        }
        var report = ImportReport(registryStatus = registryStatus)
        profiles.forEachIndexed { index, profile ->
            onProgress(index, profiles.size)
            report = importProfile(profile, names, report)
        }
        onProgress(profiles.size, profiles.size)
        val okRegistry = (registry as? Parsed.Ok)?.doc
        if (okRegistry != null) syncActive(okRegistry)
        importSettings(okRegistry, profiles)
        report.copy(quarantined = quarantine(names, profiles))
    }

    private suspend fun importProfile(p: LegacyProfile, names: List<String>, report: ImportReport): ImportReport {
        val stage = StudyStage.entries.find { it.name == p.stage }
        if (stage == null || runCatching { java.util.UUID.fromString(p.id) }.isFailure) {
            return report.copy(preserved = report.preserved + ("$REGISTRY/registry#${p.id}" to "CORRUPT_PRESERVED"))
        }
        if (db.migration().deleted(p.id) != null) return report.copy(skippedDeleted = report.skippedDeleted + p.id)
        // Every file that belongs to this profile: the known families plus anything else carrying its id.
        val docs = names.filter { p.id in it }.flatMap { file ->
            source.read(file).entries.filter { it.value is String }.map { (key, value) -> "$file/$key" to value as String }
        }.sortedBy { it.first }
        val hash = sha256(p.json + docs.joinToString("") { "\u0000${it.first}\u0000${it.second}" })
        val unit = "profile:${p.id}"
        val journal = db.migration().journal(unit)
        if (journal?.status?.startsWith("DONE") == true &&
            journal.sourceHash == hash &&
            journal.importerVersion == VERSION &&
            db.profiles().byId(p.id) != null
        ) {
            return report.copy(unchanged = report.unchanged + p.id)
        }
        val preserved = mutableMapOf<String, String>()
        db.withWriteTransaction {
            val existing = db.profiles().byId(p.id)
            db.profiles().upsert(
                ProfileEntity(
                    id = p.id, stage = stage.name, displayName = p.displayName, companionId = existing?.companionId,
                    isGuest = p.guest, createdAt = existing?.createdAt ?: clock.nowMillis(), epoch = existing?.epoch ?: 0,
                    legacySource = p.source, legacyWalletKey = p.wallet
                )
            )
            clearImported(p.id)
            checkpoint("profile:${p.id}:cleared")
            val out = Derived()
            for ((sourceKey, raw) in docs) {
                val file = sourceKey.substringBefore('/')
                val family = Family.entries.find { it.matches(file, p.id) && sourceKey.endsWith("/${it.key}") }
                val parsed = parse(raw, p.id)
                val status = when (parsed) {
                    is Parsed.Ok -> runCatching { family?.let { map(it, p.id, parsed.doc, out) } }
                        .fold({ "IMPORTED" }, { "CORRUPT_PRESERVED" })
                    is Parsed.Newer -> "NEWER_READ_ONLY"
                    is Parsed.Corrupt -> "CORRUPT_PRESERVED"
                }
                if (status != "IMPORTED") preserved[sourceKey] = status
                val version = (parsed as? Parsed.Newer)?.version ?: (parsed as? Parsed.Ok)?.doc?.optInt("version", 1) ?: 0
                db.migration().upsertDocument(
                    LegacyDocumentEntity(p.id, sourceKey, family?.name ?: "UNKNOWN", version, raw, sha256(raw), status)
                )
            }
            writeDerived(p.id, out)
            checkpoint("profile:${p.id}:written")
            db.migration().setJournal(
                MigrationJournalEntity(
                    unit,
                    p.id,
                    hash,
                    if (preserved.isEmpty()) "DONE" else "DONE_WITH_PRESERVED",
                    VERSION,
                    clock.nowMillis(),
                    preserved.entries.joinToString("; ") { "${it.key}=${it.value}" }.ifEmpty { null }
                )
            )
        }
        return report.copy(imported = report.imported + p.id, preserved = report.preserved + preserved)
    }

    private fun map(family: Family, p: String, doc: JSONObject, out: Derived) = when (family) {
        Family.LEARNER -> LegacyMappers.learner(p, doc, out)
        Family.PLAN -> LegacyMappers.plan(p, doc, out)
        Family.FOCUS -> LegacyMappers.focus(p, doc, out)
        Family.G9_STUDY -> LegacyMappers.g9Study(p, doc, out)
        Family.NATURE -> LegacyMappers.nature(p, doc, out)
        Family.SOURCE_WORKSPACE -> Unit // bookmarks: kept verbatim in legacy_document; no typed table yet
        Family.STUDENT_EXPERIENCE -> LegacyMappers.studentExperience(doc, out)
    }

    private suspend fun clearImported(p: String) = with(db.migration()) {
        clearEvents(p) // cascades item_response, outbox and event mistakes
        clearMistakes(p)
        clearDrafts(p)
        clearTasks(p)
        clearFocus(p)
        clearSolver(p)
        clearFiles(p)
        clearDocuments(p)
    }

    private suspend fun writeDerived(p: String, out: Derived) {
        out.events.forEach { (event, responses, mistakes) ->
            RoomLearningEventStore.appendUnchecked(db, p, event, responses, mistakes)
        }
        out.drafts.forEach { db.state().upsertDraft(it) }
        out.tasks.forEach { db.state().upsertTask(it) }
        out.focus.forEach { db.state().upsertFocus(it) }
        out.solver.forEach { db.state().upsertSolver(it) }
        out.files.forEach { db.state().upsertFile(it) }
        out.companionId?.let { db.profiles().setCompanion(p, it) }
    }

    /** The legacy registry decides the active profile until the switch moves to Room; a change bumps the epoch. */
    private suspend fun syncActive(registry: JSONObject) = db.withWriteTransaction {
        val active = registry.optString("active").ifEmpty { null }?.takeIf { db.profiles().byId(it) != null }
        val session = db.profiles().session()
        if (session == null || session.activeProfileId != active) {
            val epoch = (session?.epoch ?: 0) + 1
            db.profiles().setSession(SessionStateEntity(activeProfileId = active, epoch = epoch))
            active?.let { db.profiles().setEpoch(it, epoch) }
        }
    }

    private suspend fun importSettings(registry: JSONObject?, profiles: List<LegacyProfile>) {
        val demo = source.read(DEMO)
        val notices = registry?.optJSONObject("guestNotices")
        val activeExperience = registry?.optString("active")?.takeIf { id -> profiles.any { it.id == id } }
            ?.let { id -> source.read("enmath_student_experience_v1_$id")["document"] as? String }
            ?.let { parse(it, registry.optString("active")) as? Parsed.Ok }?.doc
        val values = listOf(demo["theme"], demo["language"], demo["onboarded"], notices?.toString(), activeExperience?.opt("reducedMotion"))
        val hash = sha256(values.joinToString("\u0000"))
        val journal = db.migration().journal(SETTINGS_UNIT)
        if (journal?.sourceHash == hash && journal.importerVersion == VERSION) return
        settings.update { s ->
            s.copy(
                theme = ThemeMode.entries.find { it.name == demo["theme"] } ?: s.theme,
                language = Language.entries.find { it.name == demo["language"] } ?: s.language,
                onboarded = (demo["onboarded"] as? Boolean) ?: s.onboarded,
                reducedMotion = activeExperience?.takeIf { it.has("reducedMotion") }?.optBoolean("reducedMotion") ?: s.reducedMotion,
                acknowledgedGuestStages = notices?.let { n -> StudyStage.entries.filter { n.optInt(it.name, 0) >= 1 }.toSet() }
                    ?: s.acknowledgedGuestStages
            )
        }
        db.migration().setJournal(MigrationJournalEntity(SETTINGS_UNIT, null, hash, "DONE", VERSION, clock.nowMillis(), null))
    }

    /**
     * Same discovery and ownership rules as the legacy `LocalLearnerStore.legacyCandidates`: an existing scoped
     * record whose storage key matches its recorded owner can be confirmed; names, e-mails and global markers
     * never prove ownership. A source already claimed by a profile is recorded as CLAIMED.
     */
    private suspend fun quarantine(names: List<String>, profiles: List<LegacyProfile>): List<String> {
        val demo = source.read(DEMO)

        @Suppress("UNCHECKED_CAST")
        val snapshotFiles = (demo["student_snapshot_files"] as? Set<String>).orEmpty()
        val guestFile = (demo["w1_guest_uuid"] as? String)?.let { "enmath_personal_${sha256("guest:$it")}" }
        val sources = (
            snapshotFiles + listOf(DEMO).filter { demo.containsKey("product_v1") || demo.containsKey("completed") } +
                listOfNotNull(guestFile).filter { it in names && source.read(it).containsKey("product_v1") }
            ).sorted()
        val claimed = profiles.mapNotNull { p -> p.source?.let { it to p.id } }.toMap()
        return db.withWriteTransaction {
            sources.map { s ->
                val data = source.read(s)
                val owner = data["record_owner"] as? String
                val email = owner?.removePrefix("student:")
                val confirmable = s in snapshotFiles &&
                    owner != null &&
                    owner.startsWith("student:") &&
                    !email.isNullOrBlank() &&
                    email == email.trim().lowercase(java.util.Locale.ROOT) &&
                    s == "enmath_personal_${sha256(owner)}" &&
                    (data["product_v1"] as? String)?.let { parse(it, owner = "") is Parsed.Ok } == true
                val old = db.migration().quarantined(s)
                db.migration().upsertQuarantine(
                    LegacyQuarantineEntity(
                        source = s,
                        reason = if (confirmable) "CONFIRMED_LOCAL_SCOPE_STAGE_REQUIRED" else "OWNERSHIP_UNRESOLVED_PRESERVED",
                        canConfirm = confirmable,
                        decision = if (s in claimed) "CLAIMED" else old?.decision ?: "PENDING",
                        claimedBy = claimed[s] ?: old?.claimedBy,
                        sha256 = sha256(data.toSortedMap().entries.joinToString("\u0000") { "${it.key}=${it.value}" }),
                        discoveredAt = old?.discoveredAt ?: clock.nowMillis()
                    )
                )
                s
            }
        }
    }

    companion object {
        /** Bump when a mapping changes: every profile is then re-derived from its (unchanged) source once. */
        const val VERSION = 1
        const val REGISTRY = "enmath_local_identities_v1"
        const val DEMO = "enmath_demo"
        const val SETTINGS_UNIT = "settings"
    }
}
