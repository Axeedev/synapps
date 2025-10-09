package com.example.synapps.utils

import com.example.synapps.domain.entities.Author


fun List<Author>.toReadableFormat() : String {
    return joinToString(", ")
}

fun String.toFirstUppercase() = this.replaceFirstChar {
    it.uppercase()
}