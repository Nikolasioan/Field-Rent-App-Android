package com.sportspot.app.core.network.api

import com.sportspot.app.core.model.PriceQuote
import com.sportspot.app.core.model.Promotion
import com.sportspot.app.core.model.PromotionResult
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Deals and discount codes: the price at checkout (players) and managing them (owners). */
interface PromotionApi {
    @POST("bookings/quote")
    suspend fun quote(@Body body: QuoteRequest): PriceQuote

    @GET("owner/companies/{id}/promotions")
    suspend fun list(@Path("id") companyId: String): List<Promotion>

    @POST("owner/companies/{id}/promotions")
    suspend fun create(@Path("id") companyId: String, @Body body: PromotionRequest): Promotion

    @GET("owner/companies/{id}/promotions/results")
    suspend fun results(
        @Path("id") companyId: String,
        @Query("start") start: String?,
        @Query("end") end: String?,
    ): List<PromotionResult>

    @GET("owner/promotions/{id}")
    suspend fun get(@Path("id") promotionId: String): PromotionResult

    @PUT("owner/promotions/{id}")
    suspend fun update(@Path("id") promotionId: String, @Body body: PromotionRequest): Promotion

    @POST("owner/promotions/{id}/pause")
    suspend fun pause(@Path("id") promotionId: String): Promotion

    @POST("owner/promotions/{id}/resume")
    suspend fun resume(@Path("id") promotionId: String): Promotion

    @POST("owner/promotions/{id}/end")
    suspend fun end(@Path("id") promotionId: String): Promotion

    @DELETE("owner/promotions/{id}")
    suspend fun delete(@Path("id") promotionId: String)
}
