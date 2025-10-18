package com.example.synapps.data.local.dbmodels

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class CardsWithCompilation(
    @Embedded val card: CardEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = CardCompilationCrossRef::class,
            parentColumn = "cardId",
            entityColumn = "compilationId"
        )
    )
    val compilationEntities: List<CompilationEntity>
)
