package com.example.synapps.data.local.dbmodels

import androidx.room.Embedded

data class CardWithBookEntity(
    @Embedded
    val card: CardEntity,
    val title: String,
    val authors: String
)
