package com.pawsaver.app.feature.main.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookmarkBody(
    @SerialName("listing_id")
    val listingId: Int
)

@Serializable
data class BookmarkResponse(
    val message: String
)