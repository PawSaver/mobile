package com.pawsaver.app.auth.di

import com.pawsaver.app.auth.data.repository.AuthRepositoryImpl
import com.pawsaver.app.auth.data.usecases.ContinueAsGuestUseCaseImpl
import com.pawsaver.app.auth.data.usecases.ForgotPasswordUseCaseImpl
import com.pawsaver.app.auth.data.usecases.LoginUseCaseImpl
import com.pawsaver.app.auth.data.usecases.RegisterShelterUseCaseImpl
import com.pawsaver.app.auth.data.usecases.RegisterUserUseCaseImpl
import com.pawsaver.app.auth.data.usecases.ResetPasswordUseCaseImpl
import com.pawsaver.app.auth.data.usecases.SetNewPasswordUseCaseImpl
import com.pawsaver.app.auth.data.usecases.VerifyEmailUseCaseImpl
import com.pawsaver.app.auth.domain.repository.AuthRepository
import com.pawsaver.app.auth.domain.usecases.ContinueAsGuestUseCase
import com.pawsaver.app.auth.domain.usecases.ForgotPasswordUseCase
import com.pawsaver.app.auth.domain.usecases.LoginUseCase
import com.pawsaver.app.auth.domain.usecases.RegisterShelterUseCase
import com.pawsaver.app.auth.domain.usecases.RegisterUserUseCase
import com.pawsaver.app.auth.domain.usecases.ResetPasswordUseCase
import com.pawsaver.app.auth.domain.usecases.SetNewPasswordUseCase
import com.pawsaver.app.auth.domain.usecases.VerifyEmailUseCase
import com.pawsaver.app.auth.ui.screens.forgotpassword.ForgotPasswordViewModel
import com.pawsaver.app.auth.ui.screens.newpassword.NewPasswordViewModel
import com.pawsaver.app.auth.ui.screens.resetpassword.ResetPasswordViewModel
import com.pawsaver.app.auth.ui.screens.sheltersignup.ShelterSignUpViewModel
import com.pawsaver.app.auth.ui.screens.signin.SignInViewModel
import com.pawsaver.app.auth.ui.screens.signup.UserSignUpViewModel
import com.pawsaver.app.auth.ui.screens.verifyemail.VerifyEmailViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val authModule = module {
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }

    factory<LoginUseCase> { LoginUseCaseImpl(get()) }
    factory<ContinueAsGuestUseCase> { ContinueAsGuestUseCaseImpl(get()) }
    factory<RegisterUserUseCase> { RegisterUserUseCaseImpl(get()) }
    factory<RegisterShelterUseCase> { RegisterShelterUseCaseImpl(get()) }
    factory<VerifyEmailUseCase> { VerifyEmailUseCaseImpl(get()) }
    factory<ForgotPasswordUseCase> { ForgotPasswordUseCaseImpl(get()) }
    factory<ResetPasswordUseCase> { ResetPasswordUseCaseImpl(get()) }
    factory<SetNewPasswordUseCase> { SetNewPasswordUseCaseImpl(get()) }

    viewModelOf(::SignInViewModel)
    viewModelOf(::UserSignUpViewModel)
    viewModelOf(::ShelterSignUpViewModel)
    viewModelOf(::VerifyEmailViewModel)
    viewModelOf(::ForgotPasswordViewModel)
    viewModelOf(::ResetPasswordViewModel)
    viewModelOf(::NewPasswordViewModel)
}
