package com.pawsaver.app.data.model

enum class AnimalType(val serialName: String) {
    DOG("dog"),
    CAT("cat"),
    PARROT("parrot"),
    TURTLE("turtle"),
    RABBIT("rabbit"),
    FISH("fish"),
    HAMSTER("hamster"),
    OTHER("other");

    fun prettyName(): String = serialName.replaceFirstChar(Char::titlecase)

    companion object {
        fun fromSerialName(value: String?): AnimalType =
            entries.firstOrNull { it.serialName.equals(value, ignoreCase = true) } ?: OTHER
    }
}
