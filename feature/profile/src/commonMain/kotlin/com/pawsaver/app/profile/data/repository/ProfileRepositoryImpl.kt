package com.pawsaver.app.profile.data.repository

import com.pawsaver.app.data.model.AdoptionListing
import com.pawsaver.app.data.model.PaginatedResult
import com.pawsaver.app.data.model.UserProfile
import com.pawsaver.app.data.session.SessionManager
import com.pawsaver.app.network.PawsaverApi
import com.pawsaver.app.profile.domain.repository.ProfileRepository

internal class ProfileRepositoryImpl(private val api: PawsaverApi, private val sessionManager: SessionManager) :
    ProfileRepository {
    override suspend fun getProfile(): Result<UserProfile> = api.getProfile()
    override suspend fun getMyAds(): Result<PaginatedResult<AdoptionListing>> = api.getMyAds()
    override suspend fun getBookmarks(page: Int): Result<PaginatedResult<AdoptionListing>> = api.getBookmarks(page)
    override fun isAuthenticated(): Boolean = sessionManager.isAuthenticated
    override fun signOut() = sessionManager.signOut()
}
