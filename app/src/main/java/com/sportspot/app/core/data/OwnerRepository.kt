package com.sportspot.app.core.data

import android.content.Context
import android.net.Uri
import com.sportspot.app.core.model.AvailabilityException
import com.sportspot.app.core.model.AvailabilityRule
import com.sportspot.app.core.model.Booking
import com.sportspot.app.core.model.CompanyDetail
import com.sportspot.app.core.model.Customer
import com.sportspot.app.core.model.Insights
import com.sportspot.app.core.model.InsightsPeriod
import com.sportspot.app.core.model.SeriesCreated
import com.sportspot.app.core.model.SeriesPreview
import com.sportspot.app.core.model.TodaySummary
import com.sportspot.app.core.model.DayAvailability
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.model.Schedule
import com.sportspot.app.core.network.AppError
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.apiCall
import com.sportspot.app.core.network.onSuccess
import com.sportspot.app.core.network.api.CompanyActiveRequest
import com.sportspot.app.core.network.api.CompanyRequest
import com.sportspot.app.core.network.api.CopyRulesRequest
import com.sportspot.app.core.network.api.ExceptionRequest
import com.sportspot.app.core.network.api.FieldActiveRequest
import com.sportspot.app.core.network.api.FieldRequest
import com.sportspot.app.core.network.api.InternalNotesRequest
import com.sportspot.app.core.network.api.OwnerApi
import com.sportspot.app.core.network.api.OwnerBookingRequest
import com.sportspot.app.core.network.api.OwnerCancelRequest
import com.sportspot.app.core.network.api.CancelScope
import com.sportspot.app.core.network.api.OwnerBookingEditRequest
import com.sportspot.app.core.network.api.OwnerSeriesRequest
import com.sportspot.app.core.network.api.PaymentAccountStatus
import com.sportspot.app.core.network.api.RuleRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import com.sportspot.app.core.session.SessionManager
import com.sportspot.app.core.session.SessionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OwnerRepository @Inject constructor(
    private val api: OwnerApi,
    @ApplicationContext private val context: Context,
    session: SessionManager,
) {
    /** The company currently managed in the owner area (owners can have several). */
    private val _selectedCompanyId = MutableStateFlow<String?>(null)
    val selectedCompanyId: StateFlow<String?> = _selectedCompanyId.asStateFlow()

    /** Last known list of the owner's companies, shared by the dashboard, bookings and venues tabs. */
    private val _companies = MutableStateFlow<List<CompanyDetail>?>(null)
    val companies: StateFlow<List<CompanyDetail>?> = _companies.asStateFlow()

    /** Emits after any change to bookings made from the owner area so lists can refresh. */
    private val _bookingChanges = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val bookingChanges: SharedFlow<Unit> = _bookingChanges.asSharedFlow()

    init {
        // Never leak one account's venues into the next account's session.
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            session.state.map { (it as? SessionState.SignedIn)?.user?.id }.distinctUntilChanged().collect { clear() }
        }
    }

    fun selectCompany(id: String?) {
        _selectedCompanyId.value = id
    }

    suspend fun refreshCompanies(): ApiResult<List<CompanyDetail>> = apiCall { api.companies() }.onSuccess { list ->
        _companies.value = list
        val ids = list.map { it.id }
        if (_selectedCompanyId.value !in ids) _selectedCompanyId.value = ids.firstOrNull()
    }

    suspend fun company(id: String) = apiCall { api.company(id) }.onSuccess(::cache)
    suspend fun createCompany(body: CompanyRequest) = apiCall { api.createCompany(body) }.onSuccess {
        cache(it)
        _selectedCompanyId.value = it.id
    }
    suspend fun updateCompany(id: String, body: CompanyRequest) = apiCall { api.updateCompany(id, body) }.onSuccess(::cache)
    /** [cancelBookings]: the owner agreed to cancel (and refund) the bookings still ahead. */
    suspend fun setCompanyActive(id: String, active: Boolean, cancelBookings: Boolean = false, reason: String? = null) =
        apiCall { api.setCompanyActive(id, CompanyActiveRequest(active, cancelBookings, reason?.trim()?.ifBlank { null })) }
            .onSuccess(::cache)
            .onSuccess { if (cancelBookings) _bookingChanges.tryEmit(Unit) }
    suspend fun today(companyId: String): ApiResult<TodaySummary> = apiCall { api.today(companyId) }
    /** [date] picks the calendar period around it; for [InsightsPeriod.CUSTOM] it's the first day and [end] the last. */
    suspend fun insights(
        companyId: String,
        period: InsightsPeriod,
        date: LocalDate?,
        fieldId: String?,
        end: LocalDate? = null,
    ): ApiResult<Insights> = apiCall { api.insights(companyId, period.apiValue, date?.toString(), fieldId, end?.toString()) }

    suspend fun uploadCompanyImage(companyId: String, kind: String, uri: Uri): ApiResult<CompanyDetail> {
        val part = imagePart(uri) ?: return ApiResult.Failure(AppError.Api(422, "invalid_image", ""))
        return apiCall { api.uploadCompanyImage(companyId, kind, part) }.onSuccess(::cache)
    }

    suspend fun paymentsOnboarding(companyId: String) = apiCall { api.paymentsOnboarding(companyId) }
    suspend fun paymentsStatus(companyId: String): ApiResult<PaymentAccountStatus> = apiCall { api.paymentsStatus(companyId) }

    suspend fun field(id: String): ApiResult<FieldInfo> = apiCall { api.field(id) }
    suspend fun createField(companyId: String, body: FieldRequest) = apiCall { api.createField(companyId, body) }
    suspend fun updateField(fieldId: String, body: FieldRequest) = apiCall { api.updateField(fieldId, body) }
    suspend fun setFieldActive(fieldId: String, active: Boolean, cancelBookings: Boolean = false, reason: String? = null) =
        apiCall { api.setFieldActive(fieldId, FieldActiveRequest(active, cancelBookings, reason?.trim()?.ifBlank { null })) }
            .onSuccess { if (cancelBookings) _bookingChanges.tryEmit(Unit) }
    suspend fun deleteFieldPhoto(fieldId: String, photoId: String) = apiCall { api.deleteFieldPhoto(fieldId, photoId) }

    suspend fun uploadFieldPhoto(fieldId: String, uri: Uri): ApiResult<FieldInfo> {
        val part = imagePart(uri) ?: return ApiResult.Failure(AppError.Api(422, "invalid_image", ""))
        return apiCall { api.uploadFieldPhoto(fieldId, part) }
    }

    suspend fun availability(fieldId: String, date: LocalDate): ApiResult<DayAvailability> =
        apiCall { api.availability(fieldId, date.toString()) }

    suspend fun schedule(fieldId: String): ApiResult<Schedule> = apiCall { api.schedule(fieldId) }
    suspend fun saveRule(fieldId: String, ruleId: String?, body: RuleRequest): ApiResult<AvailabilityRule> = apiCall {
        if (ruleId == null) api.createRule(fieldId, body) else api.updateRule(ruleId, body)
    }
    suspend fun deleteRule(ruleId: String) = apiCall { api.deleteRule(ruleId) }
    suspend fun copyRules(fieldId: String, targets: List<String>) = apiCall { api.copyRules(fieldId, CopyRulesRequest(targets)) }
    suspend fun createException(fieldId: String, body: ExceptionRequest): ApiResult<AvailabilityException> =
        apiCall { api.createException(fieldId, body) }
    suspend fun deleteException(id: String) = apiCall { api.deleteException(id) }

    suspend fun bookings(
        companyId: String,
        from: LocalDate,
        to: LocalDate,
        fieldId: String? = null,
        includeCancelled: Boolean = false,
    ): ApiResult<List<Booking>> = apiCall { api.bookings(companyId, from.toString(), to.toString(), fieldId, includeCancelled) }

    suspend fun booking(id: String) = apiCall { api.booking(id) }
    suspend fun createBooking(fieldId: String, body: OwnerBookingRequest) =
        apiCall { api.createBooking(fieldId, body) }.onSuccess { _bookingChanges.tryEmit(Unit) }
    suspend fun previewSeries(fieldId: String, body: OwnerSeriesRequest): ApiResult<SeriesPreview> =
        apiCall { api.previewSeries(fieldId, body) }
    suspend fun createSeries(fieldId: String, body: OwnerSeriesRequest): ApiResult<SeriesCreated> =
        apiCall { api.createSeries(fieldId, body) }.onSuccess { _bookingChanges.tryEmit(Unit) }
    suspend fun customers(companyId: String, query: String): ApiResult<List<Customer>> =
        apiCall { api.customers(companyId, query) }
    suspend fun unpaidBookings(companyId: String): ApiResult<List<Booking>> = apiCall { api.unpaidBookings(companyId) }
    suspend fun cancelBooking(id: String, reason: String, scope: CancelScope = CancelScope.THIS) =
        apiCall { api.cancelBooking(id, OwnerCancelRequest(reason.trim(), scope)) }.onSuccess { _bookingChanges.tryEmit(Unit) }
    suspend fun editBooking(id: String, body: OwnerBookingEditRequest) =
        apiCall { api.editBooking(id, body) }.onSuccess { _bookingChanges.tryEmit(Unit) }
    suspend fun setNoShow(id: String, noShow: Boolean) =
        apiCall { if (noShow) api.markNoShow(id) else api.clearNoShow(id) }.onSuccess { _bookingChanges.tryEmit(Unit) }
    suspend fun setPaid(id: String, paid: Boolean) =
        apiCall { if (paid) api.markPaid(id) else api.markUnpaid(id) }.onSuccess { _bookingChanges.tryEmit(Unit) }
    suspend fun updateNotes(id: String, notes: String?) =
        apiCall { api.updateBookingNotes(id, InternalNotesRequest(notes?.trim()?.ifBlank { null })) }

    /** Forget everything cached for the previous account. */
    fun clear() {
        _companies.value = null
        _selectedCompanyId.value = null
    }

    private fun cache(company: CompanyDetail) {
        val current = _companies.value.orEmpty()
        _companies.value = if (current.any { it.id == company.id }) {
            current.map { if (it.id == company.id) company else it }
        } else {
            current + company
        }
    }

    /** Reads a picked image. The server re-validates and re-encodes it; this only bounds the upload size. */
    private suspend fun imagePart(uri: Uri): MultipartBody.Part? = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val type = resolver.getType(uri) ?: "image/jpeg"
        if (!type.startsWith("image/")) return@withContext null
        val bytes = resolver.openInputStream(uri)?.use { input ->
            val buffer = input.readBytes()
            if (buffer.size > MAX_UPLOAD_BYTES) null else buffer
        } ?: return@withContext null
        MultipartBody.Part.createFormData("file", "upload", bytes.toRequestBody(type.toMediaTypeOrNull()))
    }

    private companion object {
        const val MAX_UPLOAD_BYTES = 8 * 1024 * 1024
    }
}
