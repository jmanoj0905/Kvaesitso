package de.mm20.launcher2.database.migrations

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/** Preserve former app tags as independent search keywords. */
class Migration_34_35 : Migration(34, 35) {
    override suspend fun migrate(connection: SQLiteConnection) {
        // Remove tag cards whose only members were apps.
        connection.execSQL(
            "DELETE FROM Searchable WHERE `type` = 'tag' AND `key` IN (" +
                "SELECT 'tag://' || app_tag.`value` FROM CustomAttributes app_tag " +
                "WHERE app_tag.`type` = 'tag' AND app_tag.`key` LIKE 'app://%' " +
                "AND NOT EXISTS (SELECT 1 FROM CustomAttributes manual_tag " +
                "WHERE manual_tag.`type` = 'tag' AND manual_tag.`value` = app_tag.`value` " +
                "AND manual_tag.`key` NOT LIKE 'app://%'))"
        )
        connection.execSQL(
            "UPDATE CustomAttributes SET `type` = 'keyword' " +
                "WHERE `type` = 'tag' AND `key` LIKE 'app://%'"
        )
    }
}
