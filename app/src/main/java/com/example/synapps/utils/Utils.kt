package com.example.synapps.utils

import com.example.synapps.domain.entities.Author
import com.example.synapps.domain.entities.Card


fun List<Author>.toReadableFormat(): String {
    return joinToString(", ")
}

fun String.toFirstUppercase() = this.replaceFirstChar {
    it.uppercase()
}

fun String.toReadableCardFormat(chunked: Int): List<String> {
    val list = mutableListOf<String>()
    val stringBuilder = StringBuilder()
    for (s in split(" ")) {
        if (stringBuilder.length + s.length <= chunked) {
            stringBuilder.append(s).append(" ")
        } else {
            list.add(stringBuilder.toString())
            stringBuilder.clear()
            stringBuilder.append(s).append(" ")
        }
    }
    if (stringBuilder.isNotEmpty()) list.add(stringBuilder.toString())
    return list
}

fun String.toBookTitle(): List<String> {
    return toReadableCardFormat(20).take(2)
}


fun Card.shouldClosePartOfTheText(): Boolean {
    return true
}



