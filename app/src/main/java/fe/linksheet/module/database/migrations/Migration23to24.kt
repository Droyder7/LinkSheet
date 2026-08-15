package fe.linksheet.module.database.migrations

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import fe.linksheet.module.database.entity.LinkHistory

object Migration23to24 : Migration(23, 24) {

    override suspend fun migrate(connection: SQLiteConnection) = connection.run {
        execSQL("CREATE TABLE IF NOT EXISTS `${LinkHistory.TABLE_NAME}` (`id` TEXT NOT NULL, `url` TEXT NOT NULL, `host` TEXT NOT NULL, `packageName` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `private` INTEGER NOT NULL DEFAULT 0, PRIMARY KEY(`id`))")
        execSQL("CREATE INDEX IF NOT EXISTS `index_${LinkHistory.TABLE_NAME}_timestamp` ON `${LinkHistory.TABLE_NAME}` (`timestamp`)")
    }
}
