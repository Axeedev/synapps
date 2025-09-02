package com.example.synapps.data.local

import androidx.room.Database
import androidx.room.RoomDatabase



abstract class Database : RoomDatabase(){

    abstract fun dao() : Dao
}