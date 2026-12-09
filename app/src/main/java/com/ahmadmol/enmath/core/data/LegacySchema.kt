package com.ahmadmol.enmath.core.data

import org.json.JSONObject

/** Local data was written by a newer app version. It is preserved, never overwritten, and not interpreted. */
class NewerLocalData(what: String, val found: Int) :
    IllegalStateException("$what has version $found; this app reads up to ${LegacySchema.SUPPORTED}. Preserved read-only.")

/**
 * E02 step 5 (AC-E02-03): replaces every `require(version == 1)` in the legacy stores.
 *
 * A newer document throws [NewerLocalData]: every existing read path already turns a failed load into its
 * storage-error state, and every write path loads first, so newer data is shown as unavailable and is
 * never overwritten by this older code. The importer keeps a verbatim copy in Room (`legacy_document`).
 */
object LegacySchema {
    const val SUPPORTED = 1

    /** True for a version this app writes; false for a missing or invalid one (corrupt); throws for a newer one. */
    fun supported(doc: JSONObject, what: String): Boolean {
        val version = doc.optInt("version", -1)
        if (version > SUPPORTED) throw NewerLocalData(what, version)
        return version == SUPPORTED
    }

    /** True when [failure] or one of its causes is newer-version data rather than damage. */
    fun isNewer(failure: Throwable?): Boolean = generateSequence(failure) { it.cause }.any { it is NewerLocalData }
}
