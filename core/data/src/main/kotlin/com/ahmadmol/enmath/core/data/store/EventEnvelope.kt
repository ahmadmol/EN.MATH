package com.ahmadmol.enmath.core.data.store

import com.ahmadmol.enmath.core.data.db.ItemResponseEntity
import com.ahmadmol.enmath.core.data.db.MistakeEntity
import com.ahmadmol.enmath.core.model.store.ItemResponse
import com.ahmadmol.enmath.core.model.store.MistakeRecord
import org.json.JSONArray
import org.json.JSONObject

/**
 * Stored form of `learning_event.payload`: the caller's payload kept byte-exact as a string, plus the
 * projections written with it. The log alone is therefore enough to rebuild `item_response` and `mistake`
 * (ARCHITECTURE_PLAN 4.1, `rebuildProjections`).
 */
internal object EventEnvelope {
    const val VERSION = 1

    fun encode(data: String, responses: List<ItemResponse>, mistakes: List<MistakeRecord>): String = JSONObject()
        .put("v", VERSION)
        .put("data", data)
        .put("responses", JSONArray(responses.map(::response)))
        .put("mistakes", JSONArray(mistakes.map(::mistake)))
        .toString()

    data class Decoded(val data: String, val responses: List<ItemResponse>, val mistakes: List<MistakeRecord>)

    /** Tolerant: unknown fields are ignored, missing lists are empty, a newer `v` still yields its `data`. */
    fun decode(raw: String): Decoded {
        val o = JSONObject(raw)
        return Decoded(
            o.getString("data"),
            objects(o.optJSONArray("responses")).map(::response),
            objects(o.optJSONArray("mistakes")).map(::mistake)
        )
    }

    fun responseRow(profileId: String, eventId: Long, r: ItemResponse) = ItemResponseEntity(
        profileId = profileId, eventId = eventId, itemId = r.itemId, templateId = r.templateId, seed = r.seed,
        response = r.response, verdict = r.verdict, misconceptionId = r.misconceptionId, hintsUsed = r.hintsUsed,
        independent = r.independent, ms = r.ms
    )

    fun mistakeRow(profileId: String, eventId: Long, m: MistakeRecord) = MistakeEntity(
        profileId = profileId,
        eventId = eventId,
        itemId = m.itemId,
        skillId = m.skillId,
        misconceptionId = m.misconceptionId,
        createdAt = m.createdAt,
        fixedAt = m.fixedAt
    )

    fun ItemResponseEntity.model() = ItemResponse(itemId, templateId, seed, response, verdict, misconceptionId, hintsUsed, independent, ms)

    fun MistakeEntity.model() = MistakeRecord(itemId, skillId, misconceptionId, createdAt, fixedAt)

    private fun objects(a: JSONArray?): List<JSONObject> = if (a == null) emptyList() else (0 until a.length()).map(a::getJSONObject)

    private fun response(r: ItemResponse) = JSONObject().put("itemId", r.itemId).put("templateId", r.templateId ?: JSONObject.NULL)
        .put("seed", r.seed ?: JSONObject.NULL).put("response", r.response).put("verdict", r.verdict ?: JSONObject.NULL)
        .put("misconceptionId", r.misconceptionId ?: JSONObject.NULL).put("hintsUsed", r.hintsUsed)
        .put("independent", r.independent).put("ms", r.ms ?: JSONObject.NULL)

    private fun response(o: JSONObject) = ItemResponse(
        itemId = o.getString("itemId"), templateId = o.str("templateId"), seed = o.long("seed"),
        response = o.getString("response"), verdict = o.str("verdict"), misconceptionId = o.str("misconceptionId"),
        hintsUsed = o.optInt("hintsUsed", 0), independent = o.optBoolean("independent", true), ms = o.long("ms")
    )

    private fun mistake(m: MistakeRecord) = JSONObject().put("itemId", m.itemId).put("skillId", m.skillId)
        .put("misconceptionId", m.misconceptionId ?: JSONObject.NULL).put("createdAt", m.createdAt)
        .put("fixedAt", m.fixedAt ?: JSONObject.NULL)

    private fun mistake(o: JSONObject) = MistakeRecord(
        o.getString("itemId"),
        o.getString("skillId"),
        o.str("misconceptionId"),
        o.getLong("createdAt"),
        o.long("fixedAt")
    )

    private fun JSONObject.str(key: String): String? = if (isNull(key)) null else optString(key)

    private fun JSONObject.long(key: String): Long? = if (isNull(key)) null else optLong(key)
}
