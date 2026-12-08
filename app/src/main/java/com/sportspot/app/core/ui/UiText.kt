package com.sportspot.app.core.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sportspot.app.core.designsystem.components.state.errorMessage
import com.sportspot.app.core.network.AppError

/** Text produced by a ViewModel without needing a Context: a resource, an error or a raw string. */
sealed interface UiText {
    data class Res(@StringRes val id: Int, val args: List<Any> = emptyList()) : UiText
    data class Error(val error: AppError) : UiText
    data class Raw(val value: String) : UiText

    @Composable
    fun asString(): String = when (this) {
        is Res -> stringResource(id, *args.toTypedArray())
        is Error -> errorMessage(error)
        is Raw -> value
    }
}
