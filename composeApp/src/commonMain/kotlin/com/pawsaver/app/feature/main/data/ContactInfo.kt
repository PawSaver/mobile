package com.pawsaver.app.feature.main.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ContactInfo(
    @SerialName("full_name")
    val fullName: String,
    val email: String,
    val phone: String,
    @SerialName("is_shelter")
    val isShelter: Boolean,
    val address: String?,
    val website: String?
)