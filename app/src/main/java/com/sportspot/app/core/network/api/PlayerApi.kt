package com.sportspot.app.core.network.api

import com.sportspot.app.core.integrity.RequiresIntegrity
import com.sportspot.app.core.model.Booking
import com.sportspot.app.core.model.BookingCreated
import com.sportspot.app.core.model.CompanyDetail
import com.sportspot.app.core.model.CompanySummary
import com.sportspot.app.core.model.DayAvailability
import com.sportspot.app.core.model.DaySummary
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.model.Page
import com.sportspot.app.core.model.PaymentSheetParams
import com.sportspot.app.core.model.Review
import com.sportspot.app.core.model.ReviewSummary
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface CompanyApi {
    @GET("companies")
    suspend fun search(
        @Query("q") query: String? = null,
        @Query("city") city: String? = null,
        @Query("sport") sport: String? = null,
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
        @Query("radius_km") radiusKm: Double? = null,
        @Query("min_rating") minRating: Double? = null,
        @Query("sort") sort: String? = null,
        @Query("deals_only") dealsOnly: Boolean? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
    ): Page<CompanySummary>

    @GET("companies/{id}")
    suspend fun company(@Path("id") id: String): CompanyDetail

    @GET("fields/{id}")
    suspend fun field(@Path("id") id: String): FieldInfo

    @GET("fields/{id}/availability")
    suspend fun availability(@Path("id") fieldId: String, @Query("date") date: String): DayAvailability

    @GET("fields/{id}/availability/calendar")
    suspend fun calendar(
        @Path("id") fieldId: String,
        @Query("start") start: String,
        @Query("days") days: Int,
    ): List<DaySummary>

    @GET("me/favorites")
    suspend fun favorites(@Query("page") page: Int = 1, @Query("page_size") pageSize: Int = 20): Page<CompanySummary>

    @PUT("me/favorites/{id}")
    suspend fun addFavorite(@Path("id") companyId: String)

    @DELETE("me/favorites/{id}")
    suspend fun removeFavorite(@Path("id") companyId: String)
}

interface BookingApi {
    @RequiresIntegrity
    @POST("bookings")
    suspend fun create(
        @Body body: CreateBookingRequest,
        @Header("Idempotency-Key") idempotencyKey: String,
    ): BookingCreated

    @GET("bookings")
    suspend fun mine(
        @Query("scope") scope: String,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
    ): Page<Booking>

    @GET("bookings/{id}")
    suspend fun get(@Path("id") id: String): Booking

    @POST("bookings/{id}/cancel")
    suspend fun cancel(@Path("id") id: String, @Body body: CancelBookingRequest): Booking

    @POST("bookings/{id}/payment")
    suspend fun resumePayment(@Path("id") id: String): PaymentSheetParams
}

interface ReviewApi {
    @GET("companies/{id}/reviews")
    suspend fun list(
        @Path("id") companyId: String,
        @Query("sort") sort: String,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
    ): Page<Review>

    @GET("companies/{id}/reviews/summary")
    suspend fun summary(@Path("id") companyId: String): ReviewSummary

    @RequiresIntegrity
    @PUT("companies/{id}/reviews/mine")
    suspend fun upsert(@Path("id") companyId: String, @Body body: ReviewRequest): Review

    @DELETE("companies/{id}/reviews/mine")
    suspend fun deleteMine(@Path("id") companyId: String)

    @PUT("owner/reviews/{id}/reply")
    suspend fun reply(@Path("id") reviewId: String, @Body body: ReplyRequest): Review

    @DELETE("owner/reviews/{id}/reply")
    suspend fun deleteReply(@Path("id") reviewId: String): Review
}
