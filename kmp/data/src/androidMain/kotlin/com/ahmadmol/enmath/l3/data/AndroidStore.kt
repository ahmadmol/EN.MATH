package com.ahmadmol.enmath.l3.data

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.ahmadmol.enmath.l3.core.Catalogue
import com.ahmadmol.enmath.l3.core.Content
import com.ahmadmol.enmath.l3.core.Store
import com.ahmadmol.enmath.l3.data.content.ContentDb
import com.ahmadmol.enmath.l3.data.db.L3Db

/** the device database (enmath-l3.db in the app's private storage) */
fun androidStore(context: Context): Store = SqlStore(AndroidSqliteDriver(L3Db.Schema, context.applicationContext, "enmath-l3.db"))

/**
 * The content database (enmath-content.db), filled from [rows] when [version] is new. It holds nothing of the student's, so an old
 * or damaged one is deleted and built again instead of migrated.
 */
fun androidContent(context: Context, version: String, rows: () -> Catalogue): Content {
    val c = context.applicationContext; val name = "enmath-content.db"
    fun driver() = AndroidSqliteDriver(ContentDb.Schema, c, name)
    val old = driver()
    try { ContentStore(old).let { if (it.version() == version) return it } } catch (_: Exception) { /* unreadable: built again below */ }
    old.close(); c.deleteDatabase(name)
    return ContentStore(driver()).also { it.fill(rows(), version) }
}
