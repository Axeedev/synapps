package com.example.synapps.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.synapps.data.local.dbmodels.BookEntity
import com.example.synapps.data.local.dbmodels.CardCompilationCrossRef
import com.example.synapps.data.local.dbmodels.CardEntity
import com.example.synapps.data.local.dbmodels.CompilationEntity


@Database(
    entities = [
        BookEntity::class, CardEntity::class,
        CompilationEntity::class,
        CardCompilationCrossRef::class
    ],
    version = 12
)
abstract class BooksDatabase : RoomDatabase() {

    abstract fun dao(): BooksDao
    companion object{
        const val DATABASE_NAME = "Books database"
    }
}