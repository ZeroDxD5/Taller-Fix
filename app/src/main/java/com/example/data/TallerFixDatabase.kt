package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.model.DefaultSuppliers
import com.example.model.DefaultTarifarioItems
import com.example.model.DefaultWorkshopTags

@Database(
    entities = [
        RepairOrderEntity::class,
        SparePartEntity::class,
        SupplierEntity::class,
        DiagnosticChecklistEntity::class,
        TechnicianTipEntity::class,
        WorkshopTagEntity::class,
        CashMovementEntity::class,
        TarifarioEntity::class
    ],
    version = 9,
    exportSchema = false
)
@TypeConverters(RepairOrderConverters::class)
abstract class TallerFixDatabase : RoomDatabase() {
    abstract fun repairOrderDao(): RepairOrderDao
    abstract fun sparePartDao(): SparePartDao
    abstract fun supplierDao(): SupplierDao
    abstract fun diagnosticDao(): DiagnosticDao
    abstract fun workshopTagDao(): WorkshopTagDao
    abstract fun cashMovementDao(): CashMovementDao
    abstract fun tarifarioDao(): TarifarioDao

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

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                createAndSeedSuppliersTable(db)
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS diagnostic_checklist_progress (
                        id TEXT NOT NULL PRIMARY KEY,
                        scopeKey TEXT NOT NULL,
                        categoryKey TEXT NOT NULL,
                        stepIndex INTEGER NOT NULL,
                        isCompleted INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS technician_tips (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        categoryKey TEXT NOT NULL,
                        title TEXT NOT NULL,
                        content TEXT NOT NULL,
                        createdAtMillis INTEGER NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE repair_orders ADD COLUMN deliveredAtMillis INTEGER"
                )
                db.execSQL(
                    "UPDATE repair_orders SET deliveredAtMillis = updatedAtMillis WHERE status = 'ENTREGADO' AND deliveredAtMillis IS NULL"
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE repair_orders ADD COLUMN labelsSerialized TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE repair_orders ADD COLUMN paymentStatus TEXT NOT NULL DEFAULT 'PENDIENTE'"
                )
                db.execSQL(
                    "ALTER TABLE repair_orders ADD COLUMN advancePaymentAmount REAL NOT NULL DEFAULT 0.0"
                )
                createAndSeedWorkshopTagsTable(db)
                createCashMovementsTable(db)
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE repair_orders ADD COLUMN ownershipDeclared INTEGER NOT NULL DEFAULT 1"
                )
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                createAndSeedTarifarioTable(db)
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE repair_orders ADD COLUMN clientSignatureBase64 TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        private fun createAndSeedSuppliersTable(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS supplier_providers (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    name TEXT NOT NULL,
                    searchUrlTemplate TEXT NOT NULL,
                    isEnabled INTEGER NOT NULL,
                    isDefault INTEGER NOT NULL,
                    createdAtMillis INTEGER NOT NULL
                )
                """.trimIndent()
            )
            val cursor = db.query("SELECT COUNT(*) FROM supplier_providers")
            val count = cursor.use { if (it.moveToFirst()) it.getInt(0) else 0 }
            if (count == 0) {
                DefaultSuppliers.entries().forEach { supplier ->
                    db.execSQL(
                        """
                        INSERT INTO supplier_providers (name, searchUrlTemplate, isEnabled, isDefault, createdAtMillis)
                        VALUES (?, ?, ?, ?, ?)
                        """.trimIndent(),
                        arrayOf<Any>(
                            supplier.name,
                            supplier.searchUrlTemplate,
                            if (supplier.isEnabled) 1 else 0,
                            if (supplier.isDefault) 1 else 0,
                            supplier.createdAtMillis
                        )
                    )
                }
            }
        }

        private fun createAndSeedWorkshopTagsTable(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS workshop_tags (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    name TEXT NOT NULL,
                    colorOption TEXT NOT NULL,
                    createdAtMillis INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS index_workshop_tags_name ON workshop_tags (name)"
            )
            val cursor = db.query("SELECT COUNT(*) FROM workshop_tags")
            val count = cursor.use { if (it.moveToFirst()) it.getInt(0) else 0 }
            if (count == 0) {
                DefaultWorkshopTags.entries().forEach { tag ->
                    db.execSQL(
                        """
                        INSERT OR IGNORE INTO workshop_tags (name, colorOption, createdAtMillis)
                        VALUES (?, ?, ?)
                        """.trimIndent(),
                        arrayOf<Any>(
                            tag.name,
                            tag.colorOption.name,
                            tag.createdAtMillis
                        )
                    )
                }
            }
        }

        private fun createCashMovementsTable(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS cash_movements (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    type TEXT NOT NULL,
                    category TEXT NOT NULL,
                    description TEXT NOT NULL,
                    amount REAL NOT NULL,
                    timestampMillis INTEGER NOT NULL
                )
                """.trimIndent()
            )
        }

        private fun createAndSeedTarifarioTable(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS tarifario_items (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    name TEXT NOT NULL,
                    category TEXT NOT NULL,
                    price REAL NOT NULL,
                    updatedAtMillis INTEGER NOT NULL
                )
                """.trimIndent()
            )
            val cursor = db.query("SELECT COUNT(*) FROM tarifario_items")
            val count = cursor.use { if (it.moveToFirst()) it.getInt(0) else 0 }
            if (count == 0) {
                val now = System.currentTimeMillis()
                DefaultTarifarioItems.entries(now).forEach { item ->
                    db.execSQL(
                        """
                        INSERT INTO tarifario_items (name, category, price, updatedAtMillis)
                        VALUES (?, ?, ?, ?)
                        """.trimIndent(),
                        arrayOf<Any>(
                            item.name,
                            item.category,
                            item.price,
                            item.updatedAtMillis
                        )
                    )
                }
            }
        }

        fun getInstance(context: Context): TallerFixDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TallerFixDatabase::class.java,
                    "tallerfix_database"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9
                    )
                    .addCallback(
                        object : Callback() {
                            override fun onCreate(db: SupportSQLiteDatabase) {
                                super.onCreate(db)
                                createAndSeedSuppliersTable(db)
                                createAndSeedWorkshopTagsTable(db)
                                createAndSeedTarifarioTable(db)
                            }
                        }
                    )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
