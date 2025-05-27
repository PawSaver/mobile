package com.pawsaver.app.feature.main.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class Gender {
    @SerialName("male")
    MALE,

    @SerialName("female")
    FEMALE;

    fun getSerialName(): String {
        return this.name.lowercase()
    }

    fun getPrettyName(): String {
        return this.getSerialName().replaceFirstChar(Char::titlecase)
    }
}