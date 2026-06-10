package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.StakeholderEntity
import com.example.data.model.VerificationRecord

@Database(entities = [StakeholderEntity::class, VerificationRecord::class], version = 2, exportSchema = false)
abstract class MahaDatabase : RoomDatabase() {
    abstract fun mahaDao(): MahaDao

    companion object {
        @Volatile
        private var INSTANCE: MahaDatabase? = null

        fun getDatabase(context: Context): MahaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MahaDatabase::class.java,
                    "maha_athithi_database"
                )
                .createFromAsset("mahaathithi_prepopulated.db")
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
