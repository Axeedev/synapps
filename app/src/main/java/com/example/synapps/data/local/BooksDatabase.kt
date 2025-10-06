package com.example.synapps.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.synapps.data.local.dbmodels.AuthorEntity
import com.example.synapps.data.local.dbmodels.BookEntity
import com.example.synapps.data.local.dbmodels.CardEntity


@Database(
    entities = [BookEntity::class, CardEntity::class],
    version = 1
)
abstract class BooksDatabase : RoomDatabase(){

    abstract fun dao() : BooksDao
}