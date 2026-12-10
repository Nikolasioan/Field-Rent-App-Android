package com.sportspot.app.feature.owner.companyeditor

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.sportspot.app.R
import com.sportspot.app.core.data.OwnerRepository
import com.sportspot.app.core.location.LocationProvider
import com.sportspot.app.core.model.Amenity
import com.sportspot.app.core.model.CompanyDetail
import com.sportspot.app.core.navigation.CompanyEditorRoute
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.api.CompanyRequest
import com.sportspot.app.core.network.api.PaymentAccountStatus
import com.sportspot.app.core.ui.UiText
import com.sportspot.app.feature.owner.components.closedMessage
import com.sportspot.app.feature.owner.components.upcomingBookings
import com.sportspot.app.feature.auth.components.Validation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

/** Editable copy of a venue. Strings mirror the text fields exactly; parsing happens on save. */
data class CompanyForm(
    val name: String = "",
    val description: String = "",
    val phone: String = "",
    val email: String = "",
    val website: String = "",
    val address: String = "",
    val city: String = "",
    val postalCode: String = "",
    val latitude: String = "",
    val longitude: String = "",
    val amenities: Set<Amenity> = emptySet(),
    val cancellationHours: Int = 24,
    val allowOnSitePayment: Boolean = true,
    val allowOnlinePayment: Boolean = false,
) {
    companion object {
        fun from(c: CompanyDetail) = CompanyForm(
            name = c.name,
            description = c.description.orEmpty(),
            phone = c.contact.phone,
            email = c.contact.email.orEmpty(),
            website = c.contact.website.orEmpty(),
            address = c.address,
            city = c.city,
            postalCode = c.postalCode.orEmpty(),
            latitude = c.latitude?.let(::formatCoordinate).orEmpty(),
            longitude = c.longitude?.let(::formatCoordinate).orEmpty(),
            amenities = c.amenities.toSet(),
            cancellationHours = c.cancellationHours,
            allowOnSitePayment = c.allowOnSitePayment,
            allowOnlinePayment = c.allowOnlinePayment,
        )

        fun formatCoordinate(value: Double): String = String.format(Locale.US, "%.6f", value)
    }
}

data class CompanyEditorUiState(
    val companyId: String? = null,
    val company: CompanyDetail? = null,
    val form: CompanyForm = CompanyForm(),
    val errors: Map<String, Int> = emptyMap(),
    val loading: Boolean = false,
    val loadError: AppError? = null,
    val saving: Boolean = false,
    val locating: Boolean = false,
    val uploading: String? = null, // "logo" | "cover"
    val payments: PaymentAccountStatus? = null,
    val startingOnboarding: Boolean = false,
    val togglingActive: Boolean = false,
    /** Bookings still ahead, when turning off needs the owner to agree to cancel them. */
    val closingWithBookings: Int? = null,
    val message: UiText? = null,
) {
    val isNew: Boolean get() = companyId == null
}

sealed interface CompanyEditorEvent {
    data class Saved(val companyId: String, val created: Boolean) : CompanyEditorEvent
    data class OpenUrl(val url: String) : CompanyEditorEvent
}

@HiltViewModel
class CompanyEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: OwnerRepository,
    private val location: LocationProvider,
) : ViewModel() {

    private val companyId = savedStateHandle.toRoute<CompanyEditorRoute>().companyId
    private val _state = MutableStateFlow(CompanyEditorUiState(companyId = companyId, loading = companyId != null))
    val state: StateFlow<CompanyEditorUiState> = _state.asStateFlow()

    private val _events = Channel<CompanyEditorEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        if (companyId != null) load()
    }

    fun load() {
        val id = companyId ?: return
        _state.update { it.copy(loading = true, loadError = null) }
        viewModelScope.launch {
            when (val result = repository.company(id)) {
                is ApiResult.Success -> _state.update {
                    it.copy(loading = false, company = result.data, form = CompanyForm.from(result.data))
                }
                is ApiResult.Failure -> _state.update { it.copy(loading = false, loadError = result.error) }
            }
            refreshPayments()
        }
    }

    fun edit(block: (CompanyForm) -> CompanyForm) = _state.update { it.copy(form = block(it.form), errors = emptyMap()) }

    fun toggleAmenity(amenity: Amenity) = edit {
        it.copy(amenities = if (amenity in it.amenities) it.amenities - amenity else it.amenities + amenity)
    }

    fun useCurrentLocation() {
        if (_state.value.locating) return
        _state.update { it.copy(locating = true) }
        viewModelScope.launch {
            val position = location.current()
            _state.update { s ->
                if (position == null) {
                    s.copy(locating = false, message = UiText.Res(R.string.explore_location_unavailable))
                } else {
                    s.copy(
                        locating = false,
                        form = s.form.copy(
                            latitude = CompanyForm.formatCoordinate(position.latitude),
                            longitude = CompanyForm.formatCoordinate(position.longitude),
                        ),
                    )
                }
            }
        }
    }

    fun save() {
        val s = _state.value
        if (s.saving) return
        val request = validate(s.form) ?: return
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            val result = if (companyId == null) repository.createCompany(request) else repository.updateCompany(companyId, request)
            when (result) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false, company = result.data) }
                    _events.trySend(CompanyEditorEvent.Saved(result.data.id, created = companyId == null))
                }
                is ApiResult.Failure -> _state.update { it.copy(saving = false, message = UiText.Error(result.error)) }
            }
        }
    }

    fun uploadImage(kind: String, uri: Uri) {
        val id = companyId ?: return
        _state.update { it.copy(uploading = kind) }
        viewModelScope.launch {
            when (val result = repository.uploadCompanyImage(id, kind, uri)) {
                is ApiResult.Success -> _state.update { it.copy(uploading = null, company = result.data) }
                is ApiResult.Failure -> _state.update {
                    it.copy(uploading = null, message = imageError(result.error))
                }
            }
        }
    }

    fun setActive(active: Boolean) = changeActive(active, cancelBookings = false, reason = null)

    /** The owner agreed to cancel the bookings still ahead (refunded, players told) and turn it off. */
    fun confirmClosure(reason: String) = changeActive(false, cancelBookings = true, reason = reason)

    fun dismissClosure() = _state.update { it.copy(closingWithBookings = null) }

    private fun changeActive(active: Boolean, cancelBookings: Boolean, reason: String?) {
        val id = companyId ?: return
        _state.update { it.copy(togglingActive = true, closingWithBookings = null) }
        viewModelScope.launch {
            when (val result = repository.setCompanyActive(id, active, cancelBookings, reason)) {
                is ApiResult.Success -> _state.update {
                    it.copy(togglingActive = false, company = result.data, message = closedMessage(cancelBookings) ?: it.message)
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

    fun startOnboarding() {
        val id = companyId ?: return
        if (_state.value.startingOnboarding) return
        _state.update { it.copy(startingOnboarding = true) }
        viewModelScope.launch {
            when (val result = repository.paymentsOnboarding(id)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(startingOnboarding = false) }
                    _events.trySend(CompanyEditorEvent.OpenUrl(result.data.url))
                }
                is ApiResult.Failure -> _state.update { it.copy(startingOnboarding = false, message = UiText.Error(result.error)) }
            }
        }
    }

    /** Called when the screen resumes, e.g. after returning from Stripe onboarding. */
    fun refreshPayments() {
        val id = companyId ?: return
        if (!_state.value.form.allowOnlinePayment && _state.value.company?.stripeAccountConnected != true) return
        viewModelScope.launch {
            val result = repository.paymentsStatus(id)
            if (result is ApiResult.Success) _state.update { it.copy(payments = result.data) }
        }
    }

    fun messageShown() = _state.update { it.copy(message = null) }

    private fun validate(form: CompanyForm): CompanyRequest? {
        val errors = buildMap {
            Validation.required(form.name)?.let { put("name", it) }
            Validation.phone(form.phone, required = true)?.let { put("phone", it) }
            if (form.email.isNotBlank()) Validation.email(form.email)?.let { put("email", it) }
            if (form.website.isNotBlank() && !form.website.trim().startsWith("https://") && !form.website.trim().startsWith("http://")) {
                put("website", R.string.validation_url)
            }
            Validation.required(form.address)?.let { put("address", it) }
            Validation.required(form.city)?.let { put("city", it) }
            val lat = form.latitude.trim()
            val lng = form.longitude.trim()
            if (lat.isNotEmpty() || lng.isNotEmpty()) {
                if (lat.toDoubleOrNull()?.takeIf { it in -90.0..90.0 } == null) put("latitude", R.string.validation_latitude)
                if (lng.toDoubleOrNull()?.takeIf { it in -180.0..180.0 } == null) put("longitude", R.string.validation_longitude)
            }
            if (!form.allowOnSitePayment && !form.allowOnlinePayment) put("payments", R.string.validation_payment_method)
        }
        if (errors.isNotEmpty()) {
            _state.update { it.copy(errors = errors, message = UiText.Res(R.string.validation_fix_errors)) }
            return null
        }
        return CompanyRequest(
            name = form.name.trim(),
            description = form.description.trim().ifBlank { null },
            email = form.email.trim().ifBlank { null },
            phone = form.phone.trim(),
            website = form.website.trim().ifBlank { null },
            address = form.address.trim(),
            city = form.city.trim(),
            postalCode = form.postalCode.trim().ifBlank { null },
            latitude = form.latitude.trim().toDoubleOrNull(),
            longitude = form.longitude.trim().toDoubleOrNull(),
            amenities = Amenity.entries.filter { it in form.amenities },
            cancellationHours = form.cancellationHours,
            allowOnSitePayment = form.allowOnSitePayment,
            allowOnlinePayment = form.allowOnlinePayment,
        )
    }

    private fun imageError(error: AppError): UiText =
        if (error is AppError.Api && error.code == "invalid_image") UiText.Res(R.string.owner_image_invalid) else UiText.Error(error)
}
