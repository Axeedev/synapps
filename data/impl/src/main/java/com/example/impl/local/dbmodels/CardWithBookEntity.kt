package com.example.impl.local.dbmodels

import androidx.room.Embedded

data class CardWithBookEntity(
    @Embedded
    val card: CardEntity,
    val title: String,
    val authors: String
)
