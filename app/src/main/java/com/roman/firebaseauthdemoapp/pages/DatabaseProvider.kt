package com.roman.firebaseauthdemoapp.pages

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    private var INSTANCE: UserDatabase? = null

    fun getDatabase(context: Context): UserDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                UserDatabase::class.java,
                "user_database"
            ).fallbackToDestructiveMigration()
                .build()
            INSTANCE = instance
            instance
        }
    }
}