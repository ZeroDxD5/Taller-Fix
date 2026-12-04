package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [RepairOrderEntity::class, SparePartEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(RepairOrderConverters::class)
abstract class TallerFixDatabase : RoomDatabase() {
    abstract fun repairOrderDao(): RepairOrderDao
    abstract fun sparePartDao(): SparePartDao

    companion object {
        @Volatile
        private var INSTANCE: TallerFixDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE repair_orders ADD COLUMN unlockPinOrPassword TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE repair_orders ADD COLUMN unlockPatternSerialized TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE repair_orders ADD COLUMN photoPathsSerialized TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE repair_orders ADD COLUMN usedSparePartId INTEGER"
                )
                db.execSQL(
                    "ALTER TABLE repair_orders ADD COLUMN usedSparePartName TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS spare_parts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        compatibleModel TEXT NOT NULL,
                        stockQuantity INTEGER NOT NULL,
                        unitCost REAL NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): TallerFixDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TallerFixDatabase::class.java,
                    "tallerfix_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
