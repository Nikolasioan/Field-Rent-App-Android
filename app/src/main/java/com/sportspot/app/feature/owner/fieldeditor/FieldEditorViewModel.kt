package com.sportspot.app.feature.owner.fieldeditor

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.R
import com.sportspot.app.core.data.OwnerRepository
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.model.FieldPhoto
import com.sportspot.app.core.model.Sport
import com.sportspot.app.core.model.Surface
import com.sportspot.app.core.navigation.FieldEditorRoute
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.api.FieldRequest
import com.sportspot.app.core.ui.UiText
import com.sportspot.app.feature.owner.components.closedMessage
import com.sportspot.app.feature.owner.components.upcomingBookings
import com.sportspot.app.core.util.Formatters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FieldForm(
    val name: String = "",
    val sport: Sport = Sport.FOOTBALL,
    val surface: Surface = Surface.ARTIFICIAL_TURF,
    val isIndoor: Boolean = false,
    val hasLighting: Boolean = true,
    val playersPerSide: String = "",
    val description: String = "",
    val basePrice: String = "",
) {
    companion object {
        fun from(f: FieldInfo) = FieldForm(
            name = f.name,
            sport = f.sport,
            surface = f.surface,
            isIndoor = f.isIndoor,
            hasLighting = f.hasLighting,
            playersPerSide = f.playersPerSide?.toString().orEmpty(),
            description = f.description.orEmpty(),
            basePrice = Formatters.priceInput(f.basePriceCents),
        )
    }
}

data class FieldEditorUiState(
    val isNew: Boolean,
    val field: FieldInfo? = null,
    val currency: String = "EUR",
    val form: FieldForm = FieldForm(),
    val errors: Map<String, Int> = emptyMap(),
    val loading: Boolean = false,
    val loadError: AppError? = null,
    val saving: Boolean = false,
    val uploadingPhoto: Boolean = false,
    val togglingActive: Boolean = false,
    /** Bookings still ahead, when turning off needs the owner to agree to cancel them. */
    val closingWithBookings: Int? = null,
    val message: UiText? = null,
) {
    val photos: List<FieldPhoto> get() = this.field?.photos.orEmpty()
    val canAddPhoto: Boolean get() = photos.size < MAX_PHOTOS

    companion object {
        const val MAX_PHOTOS = 10
    }
}

@HiltViewModel
class FieldEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: OwnerRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<FieldEditorRoute>()
    private val _state = MutableStateFlow(
        FieldEditorUiState(
            isNew = route.fieldId == null,
            loading = route.fieldId != null,
            currency = repository.companies.value?.firstOrNull { it.id == route.companyId }?.currency ?: "EUR",
        ),
    )
    val state: StateFlow<FieldEditorUiState> = _state.asStateFlow()

    private val _saved = Channel<Pair<String, Boolean>>(Channel.BUFFERED)
    /** (fieldId, created) */
    val saved = _saved.receiveAsFlow()

    init {
        load()
    }

    fun load() {
        val id = route.fieldId ?: return
        _state.update { it.copy(loading = true, loadError = null) }
        viewModelScope.launch {
            when (val result = repository.field(id)) {
                is ApiResult.Success -> _state.update {
                    it.copy(loading = false, field = result.data, form = FieldForm.from(result.data), currency = result.data.currency)
                }
                is ApiResult.Failure -> _state.update { it.copy(loading = false, loadError = result.error) }
            }
        }
    }

    fun edit(block: (FieldForm) -> FieldForm) = _state.update { it.copy(form = block(it.form), errors = emptyMap()) }

    fun selectSport(sport: Sport) = edit { form ->
        // Suggest the usual surface for the sport, but only while the user hasn't chosen one.
        val defaultSurface = defaultSurfaces[form.sport]
        form.copy(sport = sport, surface = if (form.surface == defaultSurface) defaultSurfaces.getValue(sport) else form.surface)
    }

    fun save() {
        val s = _state.value
        if (s.saving) return
        val form = s.form
        val price = Formatters.parsePriceCents(form.basePrice)
        val players = form.playersPerSide.trim().takeIf { it.isNotEmpty() }?.toIntOrNull()
        val errors = buildMap {
            if (form.name.isBlank()) put("name", R.string.validation_required)
            if (price == null || price > 10_000_000) put("price", R.string.validation_price)
            if (form.playersPerSide.isNotBlank() && (players == null || players !in 1..11)) put("players", R.string.validation_players)
        }
        if (errors.isNotEmpty()) {
            _state.update { it.copy(errors = errors) }
            return
        }
        val request = FieldRequest(
            name = form.name.trim(),
            sport = form.sport,
            surface = form.surface,
            isIndoor = form.isIndoor,
            hasLighting = form.hasLighting,
            playersPerSide = players,
            description = form.description.trim().ifBlank { null },
            basePriceCents = price!!,
        )
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            val result = route.fieldId?.let { repository.updateField(it, request) } ?: repository.createField(route.companyId, request)
            when (result) {
                is ApiResult.Success -> {
                    repository.refreshCompanies()
                    _state.update { it.copy(saving = false, field = result.data) }
                    _saved.trySend(result.data.id to (route.fieldId == null))
                }
                is ApiResult.Failure -> _state.update { it.copy(saving = false, message = UiText.Error(result.error)) }
            }
        }
    }

    fun addPhoto(uri: Uri) {
        val id = route.fieldId ?: return
        _state.update { it.copy(uploadingPhoto = true) }
        viewModelScope.launch {
            when (val result = repository.uploadFieldPhoto(id, uri)) {
                is ApiResult.Success -> _state.update { it.copy(uploadingPhoto = false, field = result.data) }
                is ApiResult.Failure -> _state.update {
                    val error = result.error
                    it.copy(
                        uploadingPhoto = false,
                        message = if (error is AppError.Api && error.code == "invalid_image") UiText.Res(R.string.owner_image_invalid) else UiText.Error(error),
                    )
                }
            }
        }
    }

    fun deletePhoto(photo: FieldPhoto) {
        val id = route.fieldId ?: return
        val before = _state.value.field
        _state.update { s -> s.copy(field = s.field?.copy(photos = s.photos - photo)) }
        viewModelScope.launch {
            when (val result = repository.deleteFieldPhoto(id, photo.id)) {
                is ApiResult.Success -> _state.update { it.copy(field = result.data) }
                is ApiResult.Failure -> _state.update { it.copy(field = before, message = UiText.Error(result.error)) }
            }
        }
    }

    fun setActive(active: Boolean) = changeActive(active, cancelBookings = false, reason = null)

    /** The owner agreed to cancel the bookings still ahead (refunded, players told) and turn it off. */
    fun confirmClosure(reason: String) = changeActive(false, cancelBookings = true, reason = reason)

    fun dismissClosure() = _state.update { it.copy(closingWithBookings = null) }

    private fun changeActive(active: Boolean, cancelBookings: Boolean, reason: String?) {
        val id = route.fieldId ?: return
        _state.update { it.copy(togglingActive = true, closingWithBookings = null) }
        viewModelScope.launch {
            when (val result = repository.setFieldActive(id, active, cancelBookings, reason)) {
                is ApiResult.Success -> {
                    repository.refreshCompanies()
                    _state.update {
                        it.copy(togglingActive = false, field = result.data, message = closedMessage(cancelBookings) ?: it.message)
                    }
                }
                is ApiResult.Failure -> _state.update {
                    val upcoming = result.error.upcomingBookings()
                    it.copy(
                        togglingActive = false,
                        closingWithBookings = upcoming,
                        message = if (upcoming == null) UiText.Error(result.error) else null,
                    )
                }
            }
        }
    }

    fun messageShown() = _state.update { it.copy(message = null) }

    private companion object {
        val defaultSurfaces = mapOf(
            Sport.FOOTBALL to Surface.ARTIFICIAL_TURF,
            Sport.BASKETBALL to Surface.HARD,
            Sport.TENNIS to Surface.CLAY,
            Sport.PADEL to Surface.SYNTHETIC,
            Sport.VOLLEYBALL to Surface.SAND,
        )
    }
}
