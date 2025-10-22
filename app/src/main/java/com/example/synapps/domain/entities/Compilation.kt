package com.example.synapps.domain.entities

data class Compilation(
    val id: Int,
    val name: String,
    val compilationSize: Int = 0
)
