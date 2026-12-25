package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [PlayerProgressEntity::class, StageRecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LumenDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        private const val DB_NAME = "lumen_bastion_save.db"

        /**
         * Explicit migration registry so future save schema upgrades never wipe player saves.
         * Add MIGRATION_1_2, etc. here whenever incrementing @Database(version).
         */
        val MIGRATIONS: Array<Migration> = arrayOf(
            // Example placeholder ready for future schema v2 additions:
            // object : Migration(1, 2) { override fun migrate(db: SupportSQLiteDatabase) { ... } }
        )

        @Volatile
        private var instance: LumenDatabase? = null

        fun getInstance(context: Context): LumenDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LumenDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(*MIGRATIONS)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
