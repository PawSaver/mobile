package com.pawsaver.app.data.model

enum class Gender(val serialName: String) {
    MALE("male"),
    FEMALE("female");

    fun prettyName(): String = serialName.replaceFirstChar(Char::titlecase)

    companion object {
        fun fromSerialName(value: String?): Gender =
            entries.firstOrNull { it.serialName.equals(value, ignoreCase = true) } ?: MALE
    }
}
