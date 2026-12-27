package com.pawsaver.app.profile.di

import com.pawsaver.app.profile.data.repository.ProfileRepositoryImpl
import com.pawsaver.app.profile.data.usecases.GetBookmarksUseCaseImpl
import com.pawsaver.app.profile.data.usecases.GetMyAdsUseCaseImpl
import com.pawsaver.app.profile.data.usecases.GetProfileUseCaseImpl
import com.pawsaver.app.profile.data.usecases.IsSignedInUseCaseImpl
import com.pawsaver.app.profile.data.usecases.SignOutUseCaseImpl
import com.pawsaver.app.profile.domain.repository.ProfileRepository
import com.pawsaver.app.profile.domain.usecases.GetBookmarksUseCase
import com.pawsaver.app.profile.domain.usecases.GetMyAdsUseCase
import com.pawsaver.app.profile.domain.usecases.GetProfileUseCase
import com.pawsaver.app.profile.domain.usecases.IsSignedInUseCase
import com.pawsaver.app.profile.domain.usecases.SignOutUseCase
import com.pawsaver.app.profile.ui.screens.bookmarks.BookmarksViewModel
import com.pawsaver.app.profile.ui.screens.myads.MyAdsViewModel
import com.pawsaver.app.profile.ui.screens.profile.ProfileViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val profileModule = module {
    single<ProfileRepository> { ProfileRepositoryImpl(get(), get()) }

    factory<GetProfileUseCase> { GetProfileUseCaseImpl(get()) }
    factory<GetMyAdsUseCase> { GetMyAdsUseCaseImpl(get()) }
    factory<GetBookmarksUseCase> { GetBookmarksUseCaseImpl(get()) }
    factory<IsSignedInUseCase> { IsSignedInUseCaseImpl(get()) }
    factory<SignOutUseCase> { SignOutUseCaseImpl(get()) }

    viewModelOf(::ProfileViewModel)
    viewModelOf(::MyAdsViewModel)
    viewModelOf(::BookmarksViewModel)
}
