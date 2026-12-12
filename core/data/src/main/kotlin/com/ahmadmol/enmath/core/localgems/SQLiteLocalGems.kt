package com.ahmadmol.enmath.core.localgems

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.DatabaseErrorHandler
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteDatabaseCorruptException
import android.database.sqlite.SQLiteOpenHelper
import com.ahmadmol.enmath.core.model.store.NewerDataReadOnlyException
import java.io.File
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The existing gems ledger file `enmath_local_gems_v1.db`, unchanged (E02 step 7, D-006 phase 1). Moved from
 * :app to :core:data in E02; package, file name, schema and rows are the same.
 *
 * E02 changes only the version handling (AC-E02-03):
 * - an older file is upgraded step by step through [GemsSchema.upgrade]; `onUpgrade` never throws;
 * - a file written by a newer app version is opened read-only: reads work, writes throw
 *   [NewerDataReadOnlyException]; the file is never downgraded or rewritten.
 */
class SQLiteLocalGems internal constructor(
    private val app: Context,
    private val schemaSql: () -> String,
    private val io: CoroutineDispatcher
) : LocalGemsStorage,
    GemsLedger {
    constructor(context: Context) : this(
        context.applicationContext,
        { context.applicationContext.assets.open("local_gems/schema.sql").bufferedReader().use { it.readText() } },
        Dispatchers.IO
    )

    private val file: File = app.getDatabasePath(GemsSchema.FILE)

    /** Decided once per process from the file header, before any open-for-write. */
    override val readOnly: Boolean by lazy { GemsSchema.diskVersion(file) > GemsSchema.VERSION }

    private val helper = object : SQLiteOpenHelper(
        app,
        GemsSchema.FILE,
        null,
        GemsSchema.VERSION,
        DatabaseErrorHandler { throw SQLiteDatabaseCorruptException("Gems data preserved; automatic deletion disabled") }
    ) {
        override fun onConfigure(db: SQLiteDatabase) {
            db.setForeignKeyConstraintsEnabled(true)
        }

        override fun onCreate(db: SQLiteDatabase) {
            GemsSchema.statements(schemaSql()).forEach(db::execSQL)
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            GemsSchema.upgrade(db, oldVersion, newVersion)
        }
    }

    private val readOnlyDb: SQLiteDatabase by lazy {
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).also { it.setForeignKeyConstraintsEnabled(true) }
    }

    private fun database(write: Boolean): SQLiteDatabase = when {
        !readOnly -> helper.writableDatabase
        write -> throw NewerDataReadOnlyException("Gems ledger", GemsSchema.diskVersion(file), GemsSchema.VERSION)
        else -> readOnlyDb
    }

    private fun values(vararg pairs: Pair<String, Any>) = ContentValues().apply {
        pairs.forEach { (k, v) ->
            when (v) {
                is String -> put(k, v)
                is Int -> put(k, v)
                is Long -> put(k, v)
                is Float -> put(k, v)
                else -> error("Unsupported value")
            }
        }
    }

    private fun rows(db: SQLiteDatabase, table: String, owner: String, visit: (Cursor) -> Unit) {
        db.query(table, null, "owner=?", arrayOf(owner), null, null, "rowid ASC").use { c -> while (c.moveToNext()) visit(c) }
    }

    private fun Cursor.str(k: String): String = getString(getColumnIndexOrThrow(k))

    private fun Cursor.int(k: String): Int = getInt(getColumnIndexOrThrow(k))

    private fun Cursor.long(k: String): Long = getLong(getColumnIndexOrThrow(k))

    private fun exists(db: SQLiteDatabase, owner: String): Boolean =
        db.query("gem_accounts", arrayOf("owner"), "owner=?", arrayOf(owner), null, null, null).use { it.moveToFirst() }

    private fun load(db: SQLiteDatabase, owner: String): GemAccount {
        var at: Long? = null
        var balance = 0
        rows(db, "gem_accounts", owner) {
            at = it.long("activated")
            balance = it.int("balance")
        }
        val excluded = mutableSetOf<String>()
        val rewards = mutableListOf<GemRewardEntry>()
        val unlocks = mutableListOf<GemUnlock>()
        val lessons = mutableSetOf<String>()
        val assessments = mutableListOf<GemAssessment>()
        rows(db, "gem_exclusions", owner) { excluded += it.str("achievement") }
        rows(db, "gem_rewards", owner) { c ->
            rewards +=
                GemRewardEntry(
                    c.str("achievement"),
                    GemReward.valueOf(c.str("kind")),
                    c.int("units"),
                    c.long("occurred"),
                    c.str("day"),
                    c.str("week")
                )
        }
        rows(db, "gem_unlocks", owner) { unlocks += GemUnlock(it.str("item"), it.int("price"), it.long("opened")) }
        rows(db, "gem_lessons", owner) { lessons += it.str("lesson") }
        rows(db, "gem_assessments", owner) {
            assessments +=
                GemAssessment(it.str("activity"), it.str("topic"), it.int("quiz") == 1, it.getFloat(it.getColumnIndexOrThrow("accuracy")))
        }
        return GemAccount(
            owner,
            checkNotNull(at),
            balance,
            excluded,
            rewards,
            unlocks,
            lessons,
            assessments
        ).also(LocalGemsPolicy::validate)
    }

    private fun <T> transaction(write: Boolean, block: (SQLiteDatabase) -> T): T {
        val db = database(write)
        if (readOnly) return block(db)
        db.beginTransaction()
        try {
            return block(db).also { db.setTransactionSuccessful() }
        } finally {
            db.endTransaction()
        }
    }

    @Synchronized override fun activate(owner: String, excluded: Set<String>, at: Long): GemAccount = transaction(write = true) { db ->
        val inserted = db.insertWithOnConflict(
            "gem_accounts",
            null,
            values("owner" to owner, "activated" to at, "balance" to 0),
            SQLiteDatabase.CONFLICT_IGNORE
        )
        if (inserted != -1L) excluded.forEach { db.insertOrThrow("gem_exclusions", null, values("owner" to owner, "achievement" to it)) }
        load(db, owner)
    }

    @Synchronized override fun read(owner: String): GemAccount = transaction(write = false) { load(it, owner) }

    @Synchronized override fun change(owner: String, transform: (GemAccount) -> GemAccount): GemAccount = transaction(write = true) { db ->
        val old = load(db, owner)
        val next = transform(old)
        check(next.owner == owner && next.activatedAt == old.activatedAt && next.excluded == old.excluded)
        check(next.rewards.containsAll(old.rewards) && next.unlocks.containsAll(old.unlocks) && next.lessons.containsAll(old.lessons))
        LocalGemsPolicy.validate(next)
        next.rewards.filter { reward -> old.rewards.none { it.key == reward.key } }.forEach {
            db.insertOrThrow(
                "gem_rewards",
                null,
                values(
                    "owner" to owner,
                    "achievement" to it.key,
                    "kind" to it.kind.name,
                    "units" to it.units,
                    "occurred" to it.at,
                    "day" to it.day,
                    "week" to it.week
                )
            )
        }
        next.unlocks.filter { grant -> old.unlocks.none { it.itemId == grant.itemId } }.forEach {
            db.insertOrThrow("gem_unlocks", null, values("owner" to owner, "item" to it.itemId, "price" to it.price, "opened" to it.at))
        }
        (next.lessons - old.lessons).forEach { db.insertOrThrow("gem_lessons", null, values("owner" to owner, "lesson" to it)) }
        next.assessments.forEach {
            db.insertWithOnConflict(
                "gem_assessments",
                null,
                values(
                    "owner" to owner,
                    "activity" to it.id,
                    "topic" to it.topic,
                    "quiz" to if (it.quiz) 1 else 0,
                    "accuracy" to it.accuracy
                ),
                SQLiteDatabase.CONFLICT_REPLACE
            )
        }
        check(db.update("gem_accounts", values("balance" to next.balance), "owner=?", arrayOf(owner)) == 1)
        next
    }

    // GemsLedger: the same operations, off the caller's thread.

    override suspend fun owners(): List<String> = withContext(io) {
        synchronized(this@SQLiteLocalGems) {
            if (!file.exists()) return@synchronized emptyList()
            transaction(write = false) { db ->
                db.query("gem_accounts", arrayOf("owner"), null, null, null, null, "rowid ASC").use { c ->
                    buildList { while (c.moveToNext()) add(c.getString(0)) }
                }
            }
        }
    }

    override suspend fun account(owner: String): GemAccount? = withContext(io) {
        synchronized(this@SQLiteLocalGems) {
            if (!file.exists()) return@synchronized null
            transaction(write = false) { db -> if (exists(db, owner)) load(db, owner) else null }
        }
    }

    override suspend fun activateAccount(owner: String, excluded: Set<String>, at: Long): GemAccount = withContext(io) {
        activate(owner, excluded, at)
    }

    override suspend fun deleteAccount(owner: String) = withContext(io) {
        synchronized(this@SQLiteLocalGems) {
            if (!file.exists()) return@synchronized
            transaction(write = true) { db ->
                listOf("gem_exclusions", "gem_rewards", "gem_unlocks", "gem_lessons", "gem_assessments", "gem_accounts")
                    .forEach { db.delete(it, "owner=?", arrayOf(owner)) }
            }
        }
    }

    override suspend fun changeAccount(owner: String, transform: (GemAccount) -> GemAccount): GemAccount = withContext(io) {
        change(owner, transform)
    }
}

/** Version ladder of the gems file. Each future version adds exactly one step and a migration test. */
object GemsSchema {
    const val FILE = "enmath_local_gems_v1.db"
    const val VERSION = 1

    /** Upgrade steps keyed by the version they produce. Empty while 1 is the only version. */
    internal val steps: Map<Int, (SQLiteDatabase) -> Unit> = emptyMap()

    fun statements(sql: String): List<String> = sql.split(';').map(String::trim).filter(String::isNotEmpty)

    /** Applies every step from [from] (exclusive) to [to]; a version with no step changes nothing. */
    internal fun upgrade(db: SQLiteDatabase, from: Int, to: Int) {
        for (version in (from + 1)..to) steps[version]?.invoke(db)
    }

    /** `PRAGMA user_version` of the file on disk, read-only; 0 when there is no file yet. */
    internal fun diskVersion(file: File): Int {
        if (!file.exists()) return 0
        return SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).use { it.version }
    }
}
