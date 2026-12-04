package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LocalAccountEntity::class,
        LocalProfileEntity::class,
        LocalDiseaseReportEntity::class,
        LocalFertilizerPlanEntity::class,
        LocalPesticideCalcEntity::class,
        LocalChatMessageEntity::class,
        LocalFarmingNoteEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class MangoDatabase : RoomDatabase() {
    abstract fun mangoDao(): MangoDao

    companion object {
        @Volatile
        private var INSTANCE: MangoDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `local_accounts` (
                        `userId` TEXT NOT NULL,
                        `username` TEXT NOT NULL,
                        `displayUsername` TEXT NOT NULL,
                        `passwordHash` TEXT NOT NULL,
                        `passwordSalt` TEXT NOT NULL,
                        `recoveryQuestion` TEXT NOT NULL,
                        `recoveryAnswerHash` TEXT NOT NULL,
                        `recoveryAnswerSalt` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`userId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_local_accounts_username` ON `local_accounts` (`username`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `local_profiles_v2` (
                        `userId` TEXT NOT NULL,
                        `username` TEXT NOT NULL,
                        `farmerName` TEXT NOT NULL,
                        `mobileNumber` TEXT NOT NULL,
                        `village` TEXT NOT NULL,
                        `district` TEXT NOT NULL,
                        `preferredLanguage` TEXT NOT NULL,
                        `orchardAreaAcres` REAL NOT NULL,
                        `mangoVariety` TEXT NOT NULL,
                        `orchardAgeYears` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`userId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT OR REPLACE INTO `local_profiles_v2` (
                        `userId`, `username`, `farmerName`, `mobileNumber`, `village`, `district`,
                        `preferredLanguage`, `orchardAreaAcres`, `mangoVariety`, `orchardAgeYears`, `updatedAtMillis`
                    )
                    SELECT `userId`, `email`, `farmerName`, `mobileNumber`, `village`, `district`,
                           `preferredLanguage`, `orchardAreaAcres`, `mangoVariety`, `orchardAgeYears`, `updatedAtMillis`
                    FROM `local_profiles`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `local_profiles`")
                db.execSQL("ALTER TABLE `local_profiles_v2` RENAME TO `local_profiles`")
            }
        }

        fun getInstance(context: Context): MangoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MangoDatabase::class.java,
                    "mangomitra_offline.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
