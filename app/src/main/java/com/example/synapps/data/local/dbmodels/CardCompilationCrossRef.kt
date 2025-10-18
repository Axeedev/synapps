package com.example.synapps.data.local.dbmodels

import androidx.room.Entity
import androidx.room.ForeignKey


@Entity(
    tableName = "card_collection_cross_ref",
    primaryKeys = ["cardId", "compilationId"],
    foreignKeys = [
        ForeignKey(
            entity = CardEntity::class,
            parentColumns = ["id"],
            childColumns = ["cardId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CompilationEntity::class,
            parentColumns = ["id"],
            childColumns = ["compilationId"],
            onDelete = ForeignKey.CASCADE
        )
    ]

)
data class CardCompilationCrossRef(
    val cardId: String,
    val compilationId: String
)
