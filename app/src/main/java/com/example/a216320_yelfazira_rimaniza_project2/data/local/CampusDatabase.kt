package com.example.a216320_yelfazira_rimaniza_project2.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [FoodEntity::class, BookingEntity::class, UserProfileEntity::class], version = 2, exportSchema = true)
abstract class CampusDatabase : RoomDatabase() {
    abstract fun foodDao(): FoodDao
    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS food_items_new (
                        id TEXT NOT NULL,
                        name TEXT NOT NULL,
                        description TEXT NOT NULL,
                        quantity INTEGER NOT NULL,
                        location TEXT NOT NULL,
                        imageUrl TEXT NOT NULL,
                        imageUri TEXT NOT NULL,
                        pickupLatitude REAL,
                        pickupLongitude REAL,
                        type TEXT NOT NULL,
                        price REAL NOT NULL,
                        originalPrice REAL NOT NULL,
                        vendorName TEXT NOT NULL,
                        ownerId TEXT,
                        isNew INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        reservedCount INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO food_items_new (
                        id, name, description, quantity, location, imageUrl, imageUri,
                        pickupLatitude, pickupLongitude, type, price, originalPrice,
                        vendorName, ownerId, isNew, status, reservedCount, createdAt
                    )
                    SELECT
                        id, name, description, quantity, location, imageUrl, imageUri,
                        pickupLatitude, pickupLongitude, type, price, originalPrice,
                        vendorName, ownerId, isNew, status, reservedCount, createdAt
                    FROM food_items
                """.trimIndent())
                db.execSQL("DROP TABLE food_items")
                db.execSQL("ALTER TABLE food_items_new RENAME TO food_items")
            }
        }

        @Volatile private var INSTANCE: CampusDatabase? = null
        fun get(context: Context): CampusDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, CampusDatabase::class.java, "campus_foodshare.db")
                .addMigrations(MIGRATION_1_2)
                .fallbackToDestructiveMigration()
                .build().also { INSTANCE = it }
        }
    }
}
