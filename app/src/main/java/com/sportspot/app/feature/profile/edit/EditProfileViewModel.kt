package com.sportspot.app.feature.profile.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sportspot.app.core.data.AuthRepository
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.ui.UiText
import com.sportspot.app.feature.auth.components.Validation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EditProfileUiState(
    val email: String = "",
    val fullName: String = "",
    val phone: String = "",
    val phoneRequired: Boolean = false,
    val nameError: Int? = null,
    val phoneError: Int? = null,
    val saving: Boolean = false,
    val error: UiText? = null,
)

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val auth: AuthRepository,
    session: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(
        session.currentUser.let { user ->
            EditProfileUiState(
                email = user?.email.orEmpty(),
                fullName = user?.fullName.orEmpty(),
                phone = user?.phone.orEmpty(),
                // Venue owners must stay reachable by their customers.
                phoneRequired = user?.isOwner == true,
            )
        },
    )
    val state: StateFlow<EditProfileUiState> = _state.asStateFlow()

    private val _saved = Channel<Unit>(Channel.CONFLATED)
    val saved = _saved.receiveAsFlow()

    fun onNameChange(value: String) = _state.update { it.copy(fullName = value, nameError = null, error = null) }
    fun onPhoneChange(value: String) = _state.update { it.copy(phone = value, phoneError = null, error = null) }

    fun save() {
        val s = _state.value
        if (s.saving) return
        val nameError = Validation.required(s.fullName)
        val phoneError = Validation.phone(s.phone, required = s.phoneRequired)
        if (nameError != null || phoneError != null) {
            _state.update { it.copy(nameError = nameError, phoneError = phoneError) }
            return
        }
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            when (val result = auth.updateProfile(s.fullName, s.phone)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false) }
                    _saved.trySend(Unit)
                }
                is ApiResult.Failure -> _state.update { it.copy(saving = false, error = UiText.Error(result.error)) }
            }
        }
    }
}
