package com.example.synapps.data.local.dbmodels

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(
    tableName = "compilations"
)
data class CompilationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val name: String
)
