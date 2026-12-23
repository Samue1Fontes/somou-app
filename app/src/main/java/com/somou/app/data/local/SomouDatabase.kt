package com.somou.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.somou.app.data.local.dao.ShoppingDao
import com.somou.app.data.local.entity.CartItemEntity
import com.somou.app.data.local.entity.GroupPreferenceEntity
import com.somou.app.data.local.entity.ShoppingTripEntity

@Database(
    entities = [
        ShoppingTripEntity::class,
        CartItemEntity::class,
        GroupPreferenceEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class SomouDatabase : RoomDatabase() {
    abstract fun shoppingDao(): ShoppingDao

    companion object {
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `group_preferences` (
                        `trip_id` INTEGER NOT NULL,
                        `group_key` TEXT NOT NULL,
                        `is_fixed_price` INTEGER,
                        `sort_order` INTEGER,
                        PRIMARY KEY(`trip_id`, `group_key`),
                        FOREIGN KEY(`trip_id`) REFERENCES `shopping_trips`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_group_preferences_trip_id` ON `group_preferences` (`trip_id`)"
                )
            }
        }
    }
}
