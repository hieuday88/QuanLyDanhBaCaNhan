package com.example.quanlydanhbacanhan.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.quanlydanhbacanhan.data.local.dao.ContactDao
import com.example.quanlydanhbacanhan.data.local.entity.ContactEntity
import com.example.quanlydanhbacanhan.data.local.entity.HistoryEntity

@Database(
        entities = [ContactEntity::class, HistoryEntity::class],
        version = 5,
        exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
        abstract val contactDao: ContactDao

        companion object {
                val MIGRATION_1_2 =
                        object : Migration(1, 2) {
                                override fun migrate(db: SupportSQLiteDatabase) {
                                        db.execSQL(
                                                "ALTER TABLE contacts ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0"
                                        )
                                }
                        }

                val MIGRATION_2_3 =
                        object : Migration(2, 3) {
                                override fun migrate(db: SupportSQLiteDatabase) {
                                        db.execSQL(
                                                "CREATE TABLE IF NOT EXISTS `interaction_history` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `contactId` INTEGER NOT NULL, `type` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, FOREIGN KEY(`contactId`) REFERENCES `contacts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
                                        )
                                        db.execSQL(
                                                "CREATE INDEX IF NOT EXISTS `index_interaction_history_contactId` ON `interaction_history` (`contactId`)"
                                        )
                                }
                        }

                val MIGRATION_3_4 =
                        object : Migration(3, 4) {
                                override fun migrate(db: SupportSQLiteDatabase) {
                                        db.execSQL("PRAGMA foreign_keys=OFF")

                                        db.execSQL("DROP INDEX IF EXISTS `index_contacts_groupId`")

                                        db.execSQL(
                                                """
                                                                CREATE TABLE IF NOT EXISTS `contacts_new` (
                                                                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                                                        `name` TEXT NOT NULL,
                                                                        `phoneNumber` TEXT NOT NULL,
                                                                        `email` TEXT NOT NULL,
                                                                        `avatarUri` TEXT,
                                                                        `isFavorite` INTEGER NOT NULL DEFAULT 0
                                                                )
                                                                """.trimIndent()
                                        )

                                        db.execSQL(
                                                """
                                                                INSERT INTO `contacts_new` (`id`, `name`, `phoneNumber`, `email`, `avatarUri`, `isFavorite`)
                                                                SELECT `id`, `name`, `phoneNumber`, `email`, `avatarUri`, `isFavorite`
                                                                FROM `contacts`
                                                                """.trimIndent()
                                        )

                                        db.execSQL("DROP TABLE `contacts`")
                                        db.execSQL(
                                                "ALTER TABLE `contacts_new` RENAME TO `contacts`"
                                        )

                                        db.execSQL("DROP TABLE IF EXISTS `groups`")

                                        db.execSQL("PRAGMA foreign_keys=ON")
                                }
                        }

                val MIGRATION_4_5 =
                        object : Migration(4, 5) {
                                override fun migrate(db: SupportSQLiteDatabase) {
                                        db.execSQL("PRAGMA foreign_keys=OFF")

                                        db.execSQL(
                                                """
                                                                CREATE TABLE IF NOT EXISTS `interaction_history_new` (
                                                                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                                                        `contactId` INTEGER,
                                                                        `phoneNumber` TEXT NOT NULL,
                                                                        `type` TEXT NOT NULL,
                                                                        `timestamp` INTEGER NOT NULL,
                                                                        FOREIGN KEY(`contactId`) REFERENCES `contacts`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                                                                )
                                                                """.trimIndent()
                                        )
                                        db.execSQL(
                                                "CREATE INDEX IF NOT EXISTS `index_interaction_history_contactId` ON `interaction_history_new` (`contactId`)"
                                        )

                                        db.execSQL(
                                                """
                                                                INSERT INTO `interaction_history_new` (`id`, `contactId`, `phoneNumber`, `type`, `timestamp`)
                                                                SELECT h.`id`, h.`contactId`, COALESCE(c.`phoneNumber`, ''), h.`type`, h.`timestamp`
                                                                FROM `interaction_history` h
                                                                LEFT JOIN `contacts` c ON c.`id` = h.`contactId`
                                                                """.trimIndent()
                                        )

                                        db.execSQL("DROP TABLE `interaction_history`")
                                        db.execSQL(
                                                "ALTER TABLE `interaction_history_new` RENAME TO `interaction_history`"
                                        )

                                        db.execSQL("PRAGMA foreign_keys=ON")
                                }
                        }
        }
}
