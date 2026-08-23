package fe.linksheet.module.database.migrations

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import fe.linksheet.module.database.entity.LinkHistory

object Migration24to25 : Migration(24, 25) {

    override suspend fun migrate(connection: SQLiteConnection) = connection.run {
        execSQL("ALTER TABLE `${LinkHistory.TABLE_NAME}` ADD COLUMN `raindrop_saved` INTEGER NOT NULL DEFAULT 0")
        execSQL("ALTER TABLE `${LinkHistory.TABLE_NAME}` ADD COLUMN `raindrop_id` TEXT")
    }
}
