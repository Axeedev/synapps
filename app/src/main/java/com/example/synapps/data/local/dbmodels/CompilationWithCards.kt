package com.example.synapps.data.local.dbmodels

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation


data class CompilationWithCards(
    @Embedded val compilationEntity: CompilationEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = CardCompilationCrossRef::class,
            parentColumn = "compilationId",
            entityColumn = "cardId"
        )
    )
    val cards: List<CardEntity>
)
