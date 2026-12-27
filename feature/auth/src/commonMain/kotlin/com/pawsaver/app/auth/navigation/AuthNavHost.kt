package com.pawsaver.app.auth.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.pawsaver.app.auth.ui.screens.forgotpassword.ForgotPasswordScreen
import com.pawsaver.app.auth.ui.screens.forgotpassword.ForgotPasswordViewModel
import com.pawsaver.app.auth.ui.screens.newpassword.NewPasswordScreen
import com.pawsaver.app.auth.ui.screens.newpassword.NewPasswordViewModel
import com.pawsaver.app.auth.ui.screens.resetpassword.ResetPasswordScreen
import com.pawsaver.app.auth.ui.screens.resetpassword.ResetPasswordViewModel
import com.pawsaver.app.auth.ui.screens.sheltersignup.ShelterSignUpScreen
import com.pawsaver.app.auth.ui.screens.sheltersignup.ShelterSignUpViewModel
import com.pawsaver.app.auth.ui.screens.signin.SignInScreenCompact
import com.pawsaver.app.auth.ui.screens.signin.SignInScreenExtended
import com.pawsaver.app.auth.ui.screens.signin.SignInViewModel
import com.pawsaver.app.auth.ui.screens.signup.UserSignUpScreen
import com.pawsaver.app.auth.ui.screens.signup.UserSignUpViewModel
import com.pawsaver.app.auth.ui.screens.verifyemail.VerifyEmailScreen
import com.pawsaver.app.auth.ui.screens.verifyemail.VerifyEmailViewModel
import com.pawsaver.app.ui.components.AppScreen
import com.pawsaver.app.ui.navigation.safeNavigateUp
import org.koin.compose.viewmodel.koinViewModel

fun NavGraphBuilder.authGraph(onNavigateToMain: () -> Unit) {
    signInDestination(onNavigateToMain)
    signUpDestinations()
    passwordResetDestinations()
}

private fun NavGraphBuilder.signInDestination(onNavigateToMain: () -> Unit) {
    composable<SignInScreenRoute> {
        AppScreen(
            viewModel = koinViewModel<SignInViewModel>(),
            eventsHandler = { event ->
                when (event) {
                    SignInViewModel.Event.NavigateToMain -> onNavigateToMain()
                    SignInViewModel.Event.NavigateToUserSignUp -> navigate(UserSignUpScreenRoute)
                    SignInViewModel.Event.NavigateToShelterSignUp -> navigate(ShelterSignUpScreenRoute)
                    SignInViewModel.Event.NavigateToForgotPassword -> navigate(ForgotPasswordScreenRoute)
                }
            },
            compactContent = { viewState -> SignInScreenCompact(viewState = viewState) },
            extendedContent = { viewState -> SignInScreenExtended(viewState = viewState) }
        )
    }
}

private fun NavGraphBuilder.signUpDestinations() {
    composable<UserSignUpScreenRoute> {
        AppScreen(
            viewModel = koinViewModel<UserSignUpViewModel>(),
            eventsHandler = { event ->
                when (event) {
                    UserSignUpViewModel.Event.NavigateBack -> safeNavigateUp()
                    is UserSignUpViewModel.Event.NavigateToVerifyEmail -> navigate(VerifyEmailScreenRoute(event.email))
                }
            },
            content = { viewState -> UserSignUpScreen(viewState = viewState) }
        )
    }
    composable<ShelterSignUpScreenRoute> {
        AppScreen(
            viewModel = koinViewModel<ShelterSignUpViewModel>(),
            eventsHandler = { event ->
                when (event) {
                    ShelterSignUpViewModel.Event.NavigateBack -> safeNavigateUp()

                    is ShelterSignUpViewModel.Event.NavigateToVerifyEmail ->
                        navigate(VerifyEmailScreenRoute(event.email))
                }
            },
            content = { viewState -> ShelterSignUpScreen(viewState = viewState) }
        )
    }
    composable<VerifyEmailScreenRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<VerifyEmailScreenRoute>()
        AppScreen(
            viewModel = koinViewModel<VerifyEmailViewModel>(),
            eventsHandler = { event ->
                when (event) {
                    VerifyEmailViewModel.Event.NavigateBack -> safeNavigateUp()

                    VerifyEmailViewModel.Event.NavigateToSignIn ->
                        popBackStack(SignInScreenRoute, inclusive = false)
                }
            },
            content = { viewState -> VerifyEmailScreen(email = route.email, viewState = viewState) }
        )
    }
}

private fun NavGraphBuilder.passwordResetDestinations() {
    composable<ForgotPasswordScreenRoute> {
        AppScreen(
            viewModel = koinViewModel<ForgotPasswordViewModel>(),
            eventsHandler = { event ->
                when (event) {
                    ForgotPasswordViewModel.Event.NavigateBack -> safeNavigateUp()

                    is ForgotPasswordViewModel.Event.NavigateToResetCode ->
                        navigate(ResetPasswordScreenRoute(event.encodedPk))
                }
            },
            content = { viewState -> ForgotPasswordScreen(viewState = viewState) }
        )
    }
    composable<ResetPasswordScreenRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<ResetPasswordScreenRoute>()
        AppScreen(
            viewModel = koinViewModel<ResetPasswordViewModel>(),
            eventsHandler = { event ->
                when (event) {
                    ResetPasswordViewModel.Event.NavigateBack -> safeNavigateUp()

                    is ResetPasswordViewModel.Event.NavigateToNewPassword ->
                        navigate(NewPasswordScreenRoute(event.encodedPk, event.resetToken))
                }
            },
            content = { viewState -> ResetPasswordScreen(encodedPk = route.encodedPk, viewState = viewState) }
        )
    }
    composable<NewPasswordScreenRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<NewPasswordScreenRoute>()
        AppScreen(
            viewModel = koinViewModel<NewPasswordViewModel>(),
            eventsHandler = { event ->
                when (event) {
                    NewPasswordViewModel.Event.NavigateToSignIn ->
                        popBackStack(SignInScreenRoute, inclusive = false)
                }
            },
            content = { viewState ->
                NewPasswordScreen(
                    encodedPk = route.encodedPk,
                    resetToken = route.resetToken,
                    viewState = viewState
                )
            }
        )
    }
}
