package com.example.impl.local.dbmodels

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index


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
    ],
    indices = [Index("cardId"), Index("compilationId"),]

)
data class CardCompilationCrossRef(
    val cardId: String,
    val compilationId: Int
)
