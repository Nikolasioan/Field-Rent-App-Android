package com.sportspot.app.core.data

import com.sportspot.app.core.location.NearMeRadius
import com.sportspot.app.core.model.CompanyDetail
import com.sportspot.app.core.model.CompanySummary
import com.sportspot.app.core.model.DayAvailability
import com.sportspot.app.core.model.DaySummary
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.model.Page
import com.sportspot.app.core.model.Sport
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.apiCall
import com.sportspot.app.core.network.onSuccess
import com.sportspot.app.core.network.api.CompanyApi
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

enum class CompanySort(val apiValue: String) {
    RECOMMENDED("recommended"),
    DISTANCE("distance"),
    RATING("rating"),
    PRICE("price"),
}

data class CompanyFilter(
    val query: String = "",
    val sport: Sport? = null,
    val sort: CompanySort = CompanySort.RECOMMENDED,
    val latitude: Double? = null,
    val longitude: Double? = null,
    /** "Near me" only shows venues within this distance of [latitude], [longitude]. */
    val radiusKm: Int = NearMeRadius.DEFAULT_KM,
    val minRating: Double? = null,
    /** Only venues with a running deal ("Deals near you"). */
    val dealsOnly: Boolean = false,
) {
    val nearMe: Boolean get() = latitude != null && longitude != null
}

@Singleton
class CompanyRepository @Inject constructor(private val api: CompanyApi) {

    /** Emits (companyId, isFavorite) whenever a favorite changes so every screen stays in sync. */
    private val _favoriteChanges = MutableSharedFlow<Pair<String, Boolean>>(extraBufferCapacity = 16)
    val favoriteChanges: SharedFlow<Pair<String, Boolean>> = _favoriteChanges.asSharedFlow()

    suspend fun search(filter: CompanyFilter, page: Int): ApiResult<Page<CompanySummary>> = apiCall {
        val sort = if (filter.sort == CompanySort.DISTANCE && filter.latitude == null) CompanySort.RECOMMENDED else filter.sort
        api.search(
            query = filter.query.trim().ifBlank { null },
            sport = filter.sport?.apiValue,
            lat = filter.latitude,
            lng = filter.longitude,
            radiusKm = if (filter.nearMe) filter.radiusKm.toDouble() else null,
            minRating = filter.minRating,
            sort = sort.apiValue,
            dealsOnly = filter.dealsOnly.takeIf { it },
            page = page,
        )
    }

    suspend fun company(id: String): ApiResult<CompanyDetail> = apiCall { api.company(id) }

    suspend fun field(id: String): ApiResult<FieldInfo> = apiCall { api.field(id) }

    suspend fun availability(fieldId: String, date: LocalDate): ApiResult<DayAvailability> =
        apiCall { api.availability(fieldId, date.toString()) }

    suspend fun calendar(fieldId: String, start: LocalDate, days: Int): ApiResult<List<DaySummary>> =
        apiCall { api.calendar(fieldId, start.toString(), days) }

    suspend fun favorites(page: Int): ApiResult<Page<CompanySummary>> = apiCall { api.favorites(page) }

    suspend fun setFavorite(companyId: String, favorite: Boolean): ApiResult<Unit> = apiCall {
        if (favorite) api.addFavorite(companyId) else api.removeFavorite(companyId)
    }.onSuccess { _favoriteChanges.tryEmit(companyId to favorite) }
}
