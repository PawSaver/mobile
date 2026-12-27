package com.pawsaver.app.profile.domain.repository

import com.pawsaver.app.data.model.AdoptionListing
import com.pawsaver.app.data.model.PaginatedResult
import com.pawsaver.app.data.model.UserProfile

internal interface ProfileRepository {
    suspend fun getProfile(): Result<UserProfile>
    suspend fun getMyAds(): Result<PaginatedResult<AdoptionListing>>
    suspend fun getBookmarks(page: Int = 1): Result<PaginatedResult<AdoptionListing>>
    fun isAuthenticated(): Boolean
    fun signOut()
}
