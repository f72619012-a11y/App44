package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [LookEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class GlamBookDatabase : RoomDatabase() {
    abstract fun lookDao(): LookDao

    companion object {
        @Volatile
        private var instance: GlamBookDatabase? = null

        fun getInstance(context: Context): GlamBookDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    GlamBookDatabase::class.java,
                    "glambook.db",
                ).build().also { instance = it }
            }
        }
    }
}
