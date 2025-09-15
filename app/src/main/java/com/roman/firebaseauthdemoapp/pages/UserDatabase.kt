package com.roman.firebaseauthdemoapp.pages

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [User::class, WeightEntry::class], version = 2, exportSchema = false)
abstract class UserDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun weightEntryDao(): WeightEntryDao
}
