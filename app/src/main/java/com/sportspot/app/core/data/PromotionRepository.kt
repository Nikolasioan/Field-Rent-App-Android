package com.sportspot.app.core.data

import com.sportspot.app.core.model.PriceQuote
import com.sportspot.app.core.model.Promotion
import com.sportspot.app.core.model.PromotionResult
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.apiCall
import com.sportspot.app.core.network.api.PromotionApi
import com.sportspot.app.core.network.api.PromotionRequest
import com.sportspot.app.core.network.api.QuoteRequest
import com.sportspot.app.core.network.onSuccess
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PromotionRepository @Inject constructor(private val api: PromotionApi) {

    /** Emits when the owner creates or changes a promotion, so lists and the dashboard refresh. */
    private val _changes = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val changes: SharedFlow<Unit> = _changes.asSharedFlow()

    /** What these slots cost the signed-in player, with the best deal or [code]. */
    suspend fun quote(fieldId: String, startAt: String, slotCount: Int, code: String?): ApiResult<PriceQuote> =
        apiCall { api.quote(QuoteRequest(fieldId, startAt, slotCount, code?.trim()?.ifBlank { null })) }

    suspend fun list(companyId: String): ApiResult<List<Promotion>> = apiCall { api.list(companyId) }

    suspend fun results(companyId: String, start: LocalDate?, end: LocalDate?): ApiResult<List<PromotionResult>> =
        apiCall { api.results(companyId, start?.toString(), end?.toString()) }

    suspend fun get(id: String): ApiResult<PromotionResult> = apiCall { api.get(id) }

    suspend fun create(companyId: String, body: PromotionRequest): ApiResult<Promotion> =
        apiCall { api.create(companyId, body) }.onSuccess { _changes.tryEmit(Unit) }

    suspend fun update(id: String, body: PromotionRequest): ApiResult<Promotion> =
        apiCall { api.update(id, body) }.onSuccess { _changes.tryEmit(Unit) }

    suspend fun setPaused(id: String, paused: Boolean): ApiResult<Promotion> =
        apiCall { if (paused) api.pause(id) else api.resume(id) }.onSuccess { _changes.tryEmit(Unit) }

    suspend fun end(id: String): ApiResult<Promotion> = apiCall { api.end(id) }.onSuccess { _changes.tryEmit(Unit) }

    suspend fun delete(id: String): ApiResult<Unit> = apiCall { api.delete(id) }.onSuccess { _changes.tryEmit(Unit) }
}
