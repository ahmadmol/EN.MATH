package com.ahmadmol.enmath.core.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.ahmadmol.enmath.core.localgems.GemsSchema
import com.ahmadmol.enmath.core.localgems.LocalGemsPolicy
import com.ahmadmol.enmath.core.localgems.SQLiteLocalGems
import com.ahmadmol.enmath.core.model.store.NewerDataReadOnlyException
import com.ahmadmol.enmath.core.testing.LegacyFixtures
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** E02 step 7 / GEMS_PARITY.md: the ledger reads back 100% of the S00 rows; versions never throw or downgrade. */
@RunWith(RobolectricTestRunner::class)
class GemsLedgerTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val file: File get() = context.getDatabasePath(GemsSchema.FILE)

    private fun ledger() = SQLiteLocalGems(context, { TestData.schemaSql() }, Dispatchers.IO)

    private fun rawRows(owner: String): Map<String, List<List<String?>>> =
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
            listOf(
                "gem_accounts",
                "gem_exclusions",
                "gem_rewards",
                "gem_unlocks",
                "gem_lessons",
                "gem_assessments"
            ).associateWith { table ->
                db.rawQuery("SELECT * FROM $table WHERE owner=? ORDER BY rowid", arrayOf(owner)).use { c ->
                    buildList { while (c.moveToNext()) add((0 until c.columnCount).map { c.getString(it) }) }
                }
            }
        }

    @Test fun ledgerReadsEveryFixtureRowExactly() = runBlocking {
        TestData.install(context, "multi-profile")
        val owners = ledger().owners()
        assertEquals(1, owners.size)
        for (owner in owners) {
            val account = ledger().account(owner)!!
            val raw = rawRows(owner)
            val accountRow = raw.getValue("gem_accounts").single()
            assertEquals(accountRow[2]!!.toInt(), account.balance)
            assertEquals(accountRow[1]!!.toLong(), account.activatedAt)
            assertEquals(
                raw.getValue("gem_rewards").map {
                    listOf(it[1], it[2], it[3], it[4], it[5], it[6])
                },
                account.rewards.map { listOf(it.key, it.kind.name, it.units.toString(), it.at.toString(), it.day, it.week) }
            )
            assertEquals(
                raw.getValue("gem_unlocks").map {
                    listOf(it[1], it[2], it[3])
                },
                account.unlocks.map { listOf(it.itemId, it.price.toString(), it.at.toString()) }
            )
            assertEquals(raw.getValue("gem_exclusions").map { it[1] }.toSet(), account.excluded)
            assertEquals(raw.getValue("gem_lessons").map { it[1] }.toSet(), account.lessons)
            assertEquals(raw.getValue("gem_assessments").size, account.assessments.size)
            // The balance is fully explained by the ledger entries (no hidden grant or reset).
            assertEquals(account.rewards.sumOf { it.units } - account.unlocks.sumOf { it.price }, account.balance)
            assertEquals(15, account.balance)
            LocalGemsPolicy.validate(account)
        }
    }

    @Test fun anUnknownOwnerHasNoAccountAndReadsDoNotCreateTheFile() = runBlocking {
        assertFalse(file.exists())
        assertEquals(null, ledger().account("nobody"))
        assertTrue(ledger().owners().isEmpty())
        assertFalse(file.exists())
    }

    @Test fun aFileFromANewerVersionOpensReadOnlyAndIsNeverRewritten() = runBlocking {
        TestData.install(context, "multi-profile")
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE).use { it.version = GemsSchema.VERSION + 1 }
        val before = LegacyFixtures.sha256(file)
        val gems = ledger()
        assertTrue(gems.readOnly)
        val owner = gems.owners().single()
        assertEquals(15, gems.account(owner)!!.balance)
        try {
            gems.change(owner) { it }
            fail("writes are refused")
        } catch (_: NewerDataReadOnlyException) {
        }
        assertEquals(before, LegacyFixtures.sha256(file))
    }

    @Test fun deletingOneOwnerLeavesEveryOtherOwnerRowForRow() = runBlocking {
        TestData.install(context, "multi-profile")
        val gems = ledger()
        val fixtureOwner = gems.owners().single()
        val before = rawRows(fixtureOwner)
        gems.activateAccount("e02-second-owner", emptySet(), 1_767_214_800_000)
        assertEquals(2, gems.owners().size)
        gems.deleteAccount("e02-second-owner")
        assertEquals(listOf(fixtureOwner), gems.owners())
        assertEquals(before, rawRows(fixtureOwner))
        gems.deleteAccount(fixtureOwner)
        assertTrue(gems.owners().isEmpty())
        assertTrue(rawRows(fixtureOwner).values.all { it.isEmpty() })
    }

    @Test fun upgradeLadderNeverThrows() {
        file.parentFile!!.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            GemsSchema.statements(TestData.schemaSql()).forEach(db::execSQL)
            GemsSchema.upgrade(db, 0, GemsSchema.VERSION)
            GemsSchema.upgrade(db, 1, 1)
        }
        // Every version above 1 needs a step; there is none yet because 1 is the only version.
        assertTrue((2..GemsSchema.VERSION).all { it in GemsSchema.steps.keys })
    }
}
