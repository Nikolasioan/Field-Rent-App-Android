package com.sportspot.app.feature.notifications.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.core.data.NotificationRepository
import com.sportspot.app.core.model.NotificationSettings
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.api.NotificationSettingsRequest
import com.sportspot.app.core.ui.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalTime
import javax.inject.Inject

data class NotificationSettingsUiState(
    val settings: NotificationSettings? = null,
    val loading: Boolean = true,
    val loadError: AppError? = null,
    val message: UiText? = null,
)

/** Changes apply at once (optimistically) and are rolled back with a message if the API refuses. */
@HiltViewModel
class NotificationSettingsViewModel @Inject constructor(private val repository: NotificationRepository) : ViewModel() {

    private val _state = MutableStateFlow(NotificationSettingsUiState())
    val state: StateFlow<NotificationSettingsUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.update { it.copy(loading = it.settings == null, loadError = null) }
        viewModelScope.launch {
            when (val result = repository.settings()) {
                is ApiResult.Success -> _state.update { it.copy(settings = result.data, loading = false) }
                is ApiResult.Failure -> _state.update { it.copy(loading = false, loadError = result.error) }
            }
        }
    }

    fun setCategory(category: String, enabled: Boolean) = change(NotificationSettingsRequest(categories = mapOf(category to enabled))) {
        it.copy(categories = it.categories.map { c -> if (c.category == category && !c.locked) c.copy(enabled = enabled) else c })
    }

    fun setQuietHours(enabled: Boolean) = change(NotificationSettingsRequest(quietHoursEnabled = enabled)) {
        it.copy(quietHoursEnabled = enabled)
    }

    fun setQuietStart(time: LocalTime) = change(NotificationSettingsRequest(quietStart = time.toApi())) {
        it.copy(quietStart = time.toApi())
    }

    fun setQuietEnd(time: LocalTime) = change(NotificationSettingsRequest(quietEnd = time.toApi())) {
        it.copy(quietEnd = time.toApi())
    }

    fun messageShown() = _state.update { it.copy(message = null) }

    private fun change(request: NotificationSettingsRequest, optimistic: (NotificationSettings) -> NotificationSettings) {
        val before = _state.value.settings ?: return
        _state.update { it.copy(settings = optimistic(before)) }
        viewModelScope.launch {
            when (val result = repository.updateSettings(request)) {
                is ApiResult.Success -> _state.update { it.copy(settings = result.data) }
                is ApiResult.Failure -> _state.update { it.copy(settings = before, message = UiText.Error(result.error)) }
            }
        }
    }

    private fun LocalTime.toApi(): String = "%02d:%02d".format(hour, minute)
}
