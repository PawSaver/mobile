package com.pawsaver.app.core.di

import com.pawsaver.app.core.network.PawsaverApi
import com.pawsaver.app.feature.login.ui.ForgotPasswordScreenViewModel
import com.pawsaver.app.feature.login.ui.NewPasswordScreenViewModel
import com.pawsaver.app.feature.login.ui.ResetPasswordScreenViewModel
import com.pawsaver.app.feature.login.ui.ShelterSignUpScreenViewModel
import com.pawsaver.app.feature.login.ui.SignInScreenViewModel
import com.pawsaver.app.feature.login.ui.UserSignUpScreenViewModel
import com.pawsaver.app.feature.login.ui.VerifyEmailScreenViewModel
import com.pawsaver.app.feature.main.ui.AddAdoptionListingScreenViewModel
import com.pawsaver.app.feature.main.ui.AddLostListingScreenViewModel
import com.pawsaver.app.feature.main.ui.AdoptionDetailsScreenViewModel
import com.pawsaver.app.feature.main.ui.MainScreenViewModel
import com.pawsaver.app.feature.main.ui.HomeScreenViewModel
import com.pawsaver.app.feature.main.ui.LostDetailsScreenViewModel
import com.pawsaver.app.feature.main.ui.LostScreenViewModel
import com.pawsaver.app.feature.main.ui.MyAdsScreenViewModel
import com.pawsaver.app.feature.main.ui.BookmarksScreenViewModel
import com.pawsaver.app.feature.main.ui.ProfileScreenViewModel
import com.russhwolf.settings.Settings
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val networkModule = module {
    single<Settings> { Settings() }
    single { PawsaverApi(get()) }
}

val viewModelModule = module {
    viewModelOf(::SignInScreenViewModel)
    viewModelOf(::UserSignUpScreenViewModel)
    viewModelOf(::ShelterSignUpScreenViewModel)
    viewModelOf(::VerifyEmailScreenViewModel)
    viewModelOf(::ForgotPasswordScreenViewModel)
    viewModelOf(::ResetPasswordScreenViewModel)
    viewModelOf(::NewPasswordScreenViewModel)
    viewModelOf(::MainScreenViewModel)
    viewModelOf(::HomeScreenViewModel)
    viewModelOf(::LostScreenViewModel)
    viewModelOf(::BookmarksScreenViewModel)
    viewModelOf(::ProfileScreenViewModel)
    viewModelOf(::AddLostListingScreenViewModel)
    viewModelOf(::AddAdoptionListingScreenViewModel)
    viewModelOf(::AdoptionDetailsScreenViewModel)
    viewModelOf(::LostDetailsScreenViewModel)
    viewModelOf(::MyAdsScreenViewModel)
}

val appModule = module {
    includes(networkModule, viewModelModule)
}