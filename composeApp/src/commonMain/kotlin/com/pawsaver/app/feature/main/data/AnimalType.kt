package com.pawsaver.app.feature.main.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class AnimalType {
    @SerialName("dog")
    DOG,

    @SerialName("cat")
    CAT,

    @SerialName("parrot")
    PARROT,

    @SerialName("turtle")
    TURTLE,

    @SerialName("rabbit")
    RABBIT,

    @SerialName("fish")
    FISH,

    @SerialName("hamster")
    HAMSTER,

    @SerialName("other")
    OTHER;

    fun getSerialName(): String {
        return this.name.lowercase()
    }

    fun getPrettyName(): String {
        return getSerialName().replaceFirstChar(Char::titlecase)
    }
}