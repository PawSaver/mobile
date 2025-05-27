package com.pawsaver.app.feature.main.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileResponse(
    val id: Int,
    val email: String,
    @SerialName("full_name")
    val fullName: String,
    @SerialName("date_joined")
    val dateJoined: String,
    val phone: String
)