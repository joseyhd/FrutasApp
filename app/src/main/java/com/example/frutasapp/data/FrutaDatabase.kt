package com.example.frutasapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Fruta::class], version = 1, exportSchema = false)
abstract class FrutaDatabase : RoomDatabase() {

    abstract fun frutaDao(): FrutaDao

    companion object {
        @Volatile
        private var INSTANCE: FrutaDatabase? = null

        fun getDatabase(context: Context): FrutaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FrutaDatabase::class.java,
                    "frutas_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
