package com.sportspot.app.core.network.api

import com.sportspot.app.core.model.AppNotification
import com.sportspot.app.core.model.NotificationSettings
import com.sportspot.app.core.model.Page
import com.sportspot.app.core.model.UnreadCount
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface NotificationApi {
    @PUT("me/push-devices")
    suspend fun registerDevice(@Body body: PushDeviceRequest)

    @POST("me/push-devices/remove")
    suspend fun removeDevice(@Body body: PushDeviceRemoveRequest)

    @GET("me/notification-settings")
    suspend fun settings(): NotificationSettings

    @PATCH("me/notification-settings")
    suspend fun updateSettings(@Body body: NotificationSettingsRequest): NotificationSettings

    @GET("me/notifications")
    suspend fun inbox(@Query("page") page: Int = 1, @Query("page_size") pageSize: Int = 20): Page<AppNotification>

    @GET("me/notifications/unread-count")
    suspend fun unreadCount(): UnreadCount

    @POST("me/notifications/{id}/read")
    suspend fun markRead(@Path("id") id: String)

    @POST("me/notifications/seen")
    suspend fun markSeen()

    @POST("me/notifications/read-all")
    suspend fun markAllRead()
}

@Serializable
data class PushDeviceRequest(
    val token: String,
    val platform: String = "android",
    val appVersion: String,
    val timezone: String,
)

@Serializable
data class PushDeviceRemoveRequest(val token: String)

/** Only the fields that are set are sent (the client encodes defaults, so nulls mean "unchanged"). */
@Serializable
data class NotificationSettingsRequest(
    val categories: Map<String, Boolean>? = null,
    val quietHoursEnabled: Boolean? = null,
    val quietStart: String? = null,
    val quietEnd: String? = null,
)
