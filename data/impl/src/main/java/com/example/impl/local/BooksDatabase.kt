package com.example.impl.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.impl.local.dbmodels.BookEntity
import com.example.impl.local.dbmodels.CardCompilationCrossRef
import com.example.impl.local.dbmodels.CardEntity
import com.example.impl.local.dbmodels.CompilationEntity


@Database(
    entities = [
        BookEntity::class, CardEntity::class,
        CompilationEntity::class,
        CardCompilationCrossRef::class
    ],
    version = 15,
    exportSchema = false
)
abstract class BooksDatabase : RoomDatabase() {

    abstract fun dao(): BooksDao

    companion object{
        const val DATABASE_NAME = "Books database"
    }
}