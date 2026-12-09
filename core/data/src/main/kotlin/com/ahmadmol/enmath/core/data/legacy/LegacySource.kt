package com.ahmadmol.enmath.core.data.legacy

import android.content.Context
import java.io.File
import java.security.MessageDigest

/**
 * Read-only view of the pre-E02 SharedPreferences files. The importer only ever calls these two functions;
 * there is no edit path, so the source cannot be changed or deleted (ARCHITECTURE_PLAN 4.2 point 3).
 */
interface LegacySource {
    /** Every SharedPreferences file name present, without the `.xml` suffix, sorted. */
    fun names(): List<String>

    /** A snapshot of all keys of one file; empty when the file does not exist. */
    fun read(name: String): Map<String, Any?>
}

/** Device implementation: lists `shared_prefs/` and reads through `getAll()` only. */
class AndroidLegacySource(private val context: Context) : LegacySource {
    private val dir = File(context.applicationInfo.dataDir, "shared_prefs")

    override fun names(): List<String> = dir.list().orEmpty().filter { it.endsWith(".xml") }.map { it.removeSuffix(".xml") }.sorted()

    override fun read(name: String): Map<String, Any?> = if (File(dir, "$name.xml").isFile) {
        context.getSharedPreferences(name, Context.MODE_PRIVATE).all.toMap()
    } else {
        emptyMap()
    }
}

internal fun sha256(value: String): String =
    MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
