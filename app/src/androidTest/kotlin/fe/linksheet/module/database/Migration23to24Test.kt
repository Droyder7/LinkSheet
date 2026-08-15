package fe.linksheet.module.database

import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.ext.junit.runners.AndroidJUnit4
import assertk.assertThat
import assertk.assertions.isEqualTo
import fe.linksheet.module.database.entity.LinkHistory
import fe.linksheet.module.database.migrations.Migration23to24
import fe.linksheet.testlib.instrument.InstrumentationTest
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
internal class Migration23to24Test : InstrumentationTest {
    private val testDb = "migration-test"
    private val sqliteDriver = BundledSQLiteDriver()

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        instrumentation = instrumentation,
        file = instrumentation.targetContext.getDatabasePath(testDb),
        driver = sqliteDriver,
        databaseClass = LinkSheetDatabase::class
    )

    @Test
    fun test() = runTest {
        helper.createDatabase(23).apply {
            execSQL("INSERT INTO openwith (host, alwaysPreferred) VALUES ('linksheet.app', 0)")
            close()
        }

        val migratedDb = helper.runMigrationsAndValidate(24, listOf(Migration23to24))

        val openWithCount = migratedDb.prepare("SELECT count(*) FROM openwith").use { stmt ->
            stmt.step()
            stmt.getInt(0)
        }
        assertThat(openWithCount).isEqualTo(1)

        val linkHistoryCount = migratedDb.prepare("SELECT count(*) FROM ${LinkHistory.TABLE_NAME}").use { stmt ->
            stmt.step()
            stmt.getInt(0)
        }
        assertThat(linkHistoryCount).isEqualTo(0)

        migratedDb.close()
    }
}
