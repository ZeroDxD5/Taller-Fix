package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [RepairOrderEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(RepairOrderConverters::class)
abstract class TallerFixDatabase : RoomDatabase() {
    abstract fun repairOrderDao(): RepairOrderDao

    companion object {
        @Volatile
        private var INSTANCE: TallerFixDatabase? = null

        fun getInstance(context: Context): TallerFixDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TallerFixDatabase::class.java,
                    "tallerfix_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
