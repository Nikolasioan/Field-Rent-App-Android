package com.sportspot.app.core.network.api

import com.sportspot.app.core.integrity.RequiresIntegrity
import com.sportspot.app.core.model.AvailabilityException
import com.sportspot.app.core.model.AvailabilityRule
import com.sportspot.app.core.model.Booking
import com.sportspot.app.core.model.CompanyDetail
import com.sportspot.app.core.model.Customer
import com.sportspot.app.core.model.DayAvailability
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.model.Insights
import com.sportspot.app.core.model.Schedule
import com.sportspot.app.core.model.SeriesCreated
import com.sportspot.app.core.model.SeriesPreview
import com.sportspot.app.core.model.TodaySummary
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface OwnerApi {
    // Companies
    @GET("owner/companies")
    suspend fun companies(): List<CompanyDetail>

    @GET("owner/companies/{id}")
    suspend fun company(@Path("id") id: String): CompanyDetail

    @RequiresIntegrity
    @POST("owner/companies")
    suspend fun createCompany(@Body body: CompanyRequest): CompanyDetail

    @PATCH("owner/companies/{id}")
    suspend fun updateCompany(@Path("id") id: String, @Body body: CompanyRequest): CompanyDetail

    @PATCH("owner/companies/{id}")
    suspend fun setCompanyActive(@Path("id") id: String, @Body body: CompanyActiveRequest): CompanyDetail

    @Multipart
    @PUT("owner/companies/{id}/images/{kind}")
    suspend fun uploadCompanyImage(
        @Path("id") id: String,
        @Path("kind") kind: String,
        @Part file: MultipartBody.Part,
    ): CompanyDetail

    // Dashboard
    @GET("owner/companies/{id}/dashboard")
    suspend fun today(@Path("id") companyId: String): TodaySummary

    @GET("owner/companies/{id}/insights")
    suspend fun insights(
        @Path("id") companyId: String,
        @Query("period") period: String,
        @Query("date") date: String?,
        @Query("field_id") fieldId: String?,
        // The last day of a custom period (included); `date` is then its first.
        @Query("end") end: String? = null,
    ): Insights

    // Payments (Stripe Connect)
    @POST("owner/companies/{id}/payments/onboarding")
    suspend fun paymentsOnboarding(@Path("id") companyId: String): OnboardingLink

    @GET("owner/companies/{id}/payments/status")
    suspend fun paymentsStatus(@Path("id") companyId: String): PaymentAccountStatus

    // Fields
    @POST("owner/companies/{id}/fields")
    suspend fun createField(@Path("id") companyId: String, @Body body: FieldRequest): FieldInfo

    @GET("owner/fields/{id}")
    suspend fun field(@Path("id") fieldId: String): FieldInfo

    @PATCH("owner/fields/{id}")
    suspend fun updateField(@Path("id") fieldId: String, @Body body: FieldRequest): FieldInfo

    @PATCH("owner/fields/{id}")
    suspend fun setFieldActive(@Path("id") fieldId: String, @Body body: FieldActiveRequest): FieldInfo

    @Multipart
    @POST("owner/fields/{id}/photos")
    suspend fun uploadFieldPhoto(@Path("id") fieldId: String, @Part file: MultipartBody.Part): FieldInfo

    @DELETE("owner/fields/{id}/photos/{photoId}")
    suspend fun deleteFieldPhoto(@Path("id") fieldId: String, @Path("photoId") photoId: String): FieldInfo

    // Schedule
    @GET("owner/fields/{id}/availability")
    suspend fun availability(@Path("id") fieldId: String, @Query("date") date: String): DayAvailability

    @GET("owner/fields/{id}/schedule")
    suspend fun schedule(@Path("id") fieldId: String): Schedule

    @POST("owner/fields/{id}/rules")
    suspend fun createRule(@Path("id") fieldId: String, @Body body: RuleRequest): AvailabilityRule

    @PUT("owner/rules/{id}")
    suspend fun updateRule(@Path("id") ruleId: String, @Body body: RuleRequest): AvailabilityRule

    @DELETE("owner/rules/{id}")
    suspend fun deleteRule(@Path("id") ruleId: String)

    @POST("owner/fields/{id}/rules/copy")
    suspend fun copyRules(@Path("id") fieldId: String, @Body body: CopyRulesRequest): CopyRulesResult

    @POST("owner/fields/{id}/exceptions")
    suspend fun createException(@Path("id") fieldId: String, @Body body: ExceptionRequest): AvailabilityException

    @DELETE("owner/exceptions/{id}")
    suspend fun deleteException(@Path("id") exceptionId: String)

    // Bookings
    @GET("owner/companies/{id}/bookings")
    suspend fun bookings(
        @Path("id") companyId: String,
        @Query("date_from") dateFrom: String,
        @Query("date_to") dateTo: String,
        @Query("field_id") fieldId: String? = null,
        @Query("include_cancelled") includeCancelled: Boolean = false,
    ): List<Booking>

    @GET("owner/companies/{id}/bookings/unpaid")
    suspend fun unpaidBookings(@Path("id") companyId: String): List<Booking>

    @GET("owner/companies/{id}/customers")
    suspend fun customers(@Path("id") companyId: String, @Query("q") query: String): List<Customer>

    @POST("owner/fields/{id}/bookings")
    suspend fun createBooking(@Path("id") fieldId: String, @Body body: OwnerBookingRequest): Booking

    @POST("owner/fields/{id}/bookings/series/preview")
    suspend fun previewSeries(@Path("id") fieldId: String, @Body body: OwnerSeriesRequest): SeriesPreview

    @POST("owner/fields/{id}/bookings/series")
    suspend fun createSeries(@Path("id") fieldId: String, @Body body: OwnerSeriesRequest): SeriesCreated

    @GET("owner/bookings/{id}")
    suspend fun booking(@Path("id") bookingId: String): Booking

    @PATCH("owner/bookings/{id}")
    suspend fun updateBookingNotes(@Path("id") bookingId: String, @Body body: InternalNotesRequest): Booking

    @PATCH("owner/bookings/{id}")
    suspend fun editBooking(@Path("id") bookingId: String, @Body body: OwnerBookingEditRequest): Booking

    @POST("owner/bookings/{id}/no-show")
    suspend fun markNoShow(@Path("id") bookingId: String): Booking

    @DELETE("owner/bookings/{id}/no-show")
    suspend fun clearNoShow(@Path("id") bookingId: String): Booking

    @POST("owner/bookings/{id}/cancel")
    suspend fun cancelBooking(@Path("id") bookingId: String, @Body body: OwnerCancelRequest): Booking

    @POST("owner/bookings/{id}/paid")
    suspend fun markPaid(@Path("id") bookingId: String): Booking

    @DELETE("owner/bookings/{id}/paid")
    suspend fun markUnpaid(@Path("id") bookingId: String): Booking
}
