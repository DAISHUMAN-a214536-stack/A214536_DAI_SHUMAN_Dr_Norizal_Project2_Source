
package com.example.a214536_daishuman_drnorizal_project1.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

import com.example.a214536_daishuman_drnorizal_project1.data.dao.FoodDao
import com.example.a214536_daishuman_drnorizal_project1.data.dao.RegistrationDao
import com.example.a214536_daishuman_drnorizal_project1.data.entity.FoodEntity
import com.example.a214536_daishuman_drnorizal_project1.data.entity.RegistrationEntity

@Database(
    entities = [
        RegistrationEntity::class,
        FoodEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // Original Project 1 DAO
    abstract fun registrationDao(): RegistrationDao

    // New Project 2 DAO
    abstract fun foodDao(): FoodDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Migration from database version 1 to version 2
        private val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `foods` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `barcode` TEXT NOT NULL,
                        `productName` TEXT NOT NULL,
                        `imageUrl` TEXT,
                        `expiryDate` TEXT NOT NULL,
                        `quantity` INTEGER NOT NULL,
                        `isDonated` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        // Get database instance
        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "zero_waste_bridge_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()

                INSTANCE = instance

                instance
            }
        }
    }
}
