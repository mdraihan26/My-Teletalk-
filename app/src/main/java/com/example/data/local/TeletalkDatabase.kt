package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserAccountEntity::class,
        TransactionEntity::class,
        ActivePackEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TeletalkDatabase : RoomDatabase() {
    abstract fun teletalkDao(): TeletalkDao

    companion object {
        @Volatile
        private var instance: TeletalkDatabase? = null

        fun getInstance(context: Context): TeletalkDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TeletalkDatabase::class.java,
                    "teletalk_local.db"
                ).build().also { instance = it }
            }
        }
    }
}
