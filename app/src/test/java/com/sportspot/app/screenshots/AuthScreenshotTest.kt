package com.sportspot.app.screenshots

import android.app.Application
import com.sportspot.app.R
import com.sportspot.app.core.auth.SocialProvider
import com.sportspot.app.core.ui.UiText
import com.sportspot.app.feature.auth.forgotpassword.ForgotPasswordContent
import com.sportspot.app.feature.auth.forgotpassword.ForgotPasswordUiState
import com.sportspot.app.feature.auth.forgotpassword.ResetStep
import com.sportspot.app.feature.auth.login.LoginContent
import com.sportspot.app.feature.auth.login.LoginUiState
import com.sportspot.app.feature.auth.register.RegisterContent
import com.sportspot.app.feature.auth.register.RegisterUiState
import com.sportspot.app.feature.auth.verifyemail.VerifyEmailContent
import com.sportspot.app.feature.auth.verifyemail.VerifyEmailUiState
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Layout checks of the sign-in pages on phones, tablets, dark mode and large Greek text. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class)
class AuthScreenshotTest {

    private val providers = listOf(SocialProvider.GOOGLE, SocialProvider.FACEBOOK)

    @Test
    fun login() = captureAllVariants("login") {
        LoginContent(
            state = LoginUiState(email = "maria@example.com"),
            providers = providers,
            onEmailChange = {},
            onPasswordChange = {},
            onSubmit = {},
            onSocial = {},
            onForgotPassword = {},
            onRegister = {},
            onBack = {},
        )
    }

    @Test
    fun loginWithError() = captureAllVariants("login_error") {
        LoginContent(
            state = LoginUiState(email = "maria@example.com", password = "secret", error = UiText.Raw("Wrong email or password")),
            providers = emptyList(),
            onEmailChange = {},
            onPasswordChange = {},
            onSubmit = {},
            onSocial = {},
            onForgotPassword = {},
            onRegister = {},
            onBack = null,
        )
    }

    @Test
    fun register() = captureAllVariants("register") {
        RegisterContent(
            state = RegisterUiState(isOwner = true, fullName = "Maria Papadopoulou"),
            providers = providers,
            onOwnerChange = {},
            onNameChange = {},
            onEmailChange = {},
            onPhoneChange = {},
            onPasswordChange = {},
            onSubmit = {},
            onSocial = {},
            onBack = {},
        )
    }

    @Test
    fun registerEmailTaken() = captureAllVariants("register_email_taken") {
        RegisterContent(
            state = RegisterUiState(fullName = "Maria", email = "maria@example.com", emailError = R.string.validation_email_taken),
            providers = emptyList(),
            onOwnerChange = {},
            onNameChange = {},
            onEmailChange = {},
            onPhoneChange = {},
            onPasswordChange = {},
            onSubmit = {},
            onSocial = {},
            onBack = {},
        )
    }

    @Test
    fun verifyEmail() = captureAllVariants("verify_email") {
        VerifyEmailContent(
            state = VerifyEmailUiState(email = "maria.papadopoulou@example.com", code = "1234", resendIn = 42),
            onCodeChange = {},
            onVerify = {},
            onResend = {},
            onLater = {},
        )
    }

    @Test
    fun forgotPasswordRequest() = captureAllVariants("forgot_password_request") {
        ForgotPasswordContent(
            state = ForgotPasswordUiState(email = "maria@example.com"),
            onEmailChange = {},
            onRequestCode = {},
            onCodeChange = {},
            onPasswordChange = {},
            onReset = {},
            onResend = {},
            onDone = {},
            onBack = {},
        )
    }

    @Test
    fun forgotPasswordReset() = captureAllVariants("forgot_password_reset") {
        ForgotPasswordContent(
            state = ForgotPasswordUiState(step = ResetStep.RESET, email = "maria@example.com", code = "482913"),
            onEmailChange = {},
            onRequestCode = {},
            onCodeChange = {},
            onPasswordChange = {},
            onReset = {},
            onResend = {},
            onDone = {},
            onBack = {},
        )
    }
}
