package com.pawsaver.app.core.di

import com.pawsaver.app.core.network.ApiClient
import com.pawsaver.app.core.network.PawsaverApi
import com.pawsaver.app.core.repository.AuthRepository
import com.pawsaver.app.core.repository.AuthRepositoryImpl
import com.pawsaver.app.core.repository.ListingsRepository
import com.pawsaver.app.core.repository.ListingsRepositoryImpl
import com.pawsaver.app.core.repository.ProfileRepository
import com.pawsaver.app.core.repository.ProfileRepositoryImpl
import com.pawsaver.app.core.security.TokenStorage
import com.pawsaver.app.core.security.createTokenStorage
import com.russhwolf.settings.Settings
import io.ktor.client.HttpClient
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import com.pawsaver.app.feature.login.ui.ForgotPasswordScreenViewModel
import com.pawsaver.app.feature.login.ui.NewPasswordScreenViewModel
import com.pawsaver.app.feature.login.ui.ResetPasswordScreenViewModel
import com.pawsaver.app.feature.login.ui.ShelterSignUpScreenViewModel
import com.pawsaver.app.feature.login.ui.SignInScreenViewModel
import com.pawsaver.app.feature.login.ui.UserSignUpScreenViewModel
import com.pawsaver.app.feature.login.ui.VerifyEmailScreenViewModel
import com.pawsaver.app.feature.main.ui.AddAdoptionListingScreenViewModel
import com.pawsaver.app.feature.main.ui.HomeScreenViewModel
import com.pawsaver.app.feature.main.ui.LostScreenViewModel
import com.pawsaver.app.feature.main.ui.ProfileScreenViewModel
import com.pawsaver.app.feature.main.ui.AddLostListingScreenViewModel
import com.pawsaver.app.feature.main.ui.AdoptionDetailsScreenViewModel
import com.pawsaver.app.feature.main.ui.LostDetailsScreenViewModel
import com.pawsaver.app.feature.main.ui.MyAdsScreenViewModel

val networkModule = module {
    single { ApiClient.createHttpClient() }
    single<Settings> { Settings() }
    single<TokenStorage> { createTokenStorage() }
    // Legacy API for backward compatibility
    single { PawsaverApi(get()) }
}

val repositoryModule = module {
    single<AuthRepository> { AuthRepositoryImpl(get(), get<TokenStorage>()) }
    single<ListingsRepository> { ListingsRepositoryImpl(get(), get()) }
    single<ProfileRepository> { ProfileRepositoryImpl(get(), get()) }
}

val viewModelModule = module {
    viewModelOf(::SignInScreenViewModel)
    viewModelOf(::UserSignUpScreenViewModel)
    viewModelOf(::ShelterSignUpScreenViewModel)
    viewModelOf(::VerifyEmailScreenViewModel)
    viewModelOf(::ForgotPasswordScreenViewModel)
    viewModelOf(::ResetPasswordScreenViewModel)
    viewModelOf(::NewPasswordScreenViewModel)
    viewModelOf(::HomeScreenViewModel)
    viewModelOf(::LostScreenViewModel)
    viewModelOf(::ProfileScreenViewModel)
    viewModelOf(::AddLostListingScreenViewModel)
    viewModelOf(::AddAdoptionListingScreenViewModel)
    viewModelOf(::AdoptionDetailsScreenViewModel)
    viewModelOf(::LostDetailsScreenViewModel)
    viewModelOf(::MyAdsScreenViewModel)
}

val appModule = module {
    includes(networkModule, repositoryModule, viewModelModule)
}