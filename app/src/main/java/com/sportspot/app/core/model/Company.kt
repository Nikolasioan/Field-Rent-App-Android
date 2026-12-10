package com.sportspot.app.core.model

import kotlinx.serialization.Serializable

@Serializable
data class Page<T>(
    val items: List<T>,
    val total: Int,
    val page: Int,
    val pageSize: Int,
) {
    val hasNext: Boolean get() = page * pageSize < total
}

@Serializable
data class CompanySummary(
    val id: String,
    val name: String,
    val city: String,
    val address: String,
    val logoUrl: String? = null,
    val coverUrl: String? = null,
    val ratingAvg: Double,
    val ratingCount: Int,
    val sports: List<Sport>,
    val minPriceCents: Int? = null,
    val currency: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val distanceKm: Double? = null,
    val isFavorite: Boolean = false,
    /** The venue's biggest running deal, for the "Deal" badge. */
    val deal: Deal? = null,
    /** Only in the "Recommended" order: why the venue is suggested to this person. */
    val recommendation: Recommendation? = null,
)

@Serializable
data class CompanyContact(
    val phone: String,
    val email: String? = null,
    val website: String? = null,
)

@Serializable
data class CompanyDetail(
    val id: String,
    val name: String,
    val city: String,
    val address: String,
    val logoUrl: String? = null,
    val coverUrl: String? = null,
    val ratingAvg: Double,
    val ratingCount: Int,
    val sports: List<Sport>,
    val minPriceCents: Int? = null,
    val currency: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isFavorite: Boolean = false,
    val description: String? = null,
    val postalCode: String? = null,
    val country: String,
    val timezone: String,
    val amenities: List<Amenity> = emptyList(),
    val contact: CompanyContact,
    val cancellationHours: Int,
    val allowOnSitePayment: Boolean,
    val onlinePaymentAvailable: Boolean,
    val fields: List<FieldInfo> = emptyList(),
    val deals: List<Deal> = emptyList(),
    // Owner-only (present on /owner endpoints)
    val isActive: Boolean = true,
    val allowOnlinePayment: Boolean = false,
    val stripeAccountConnected: Boolean = false,
    val stripeChargesEnabled: Boolean = false,
)

@Serializable
data class FieldPhoto(val id: String, val url: String)

@Serializable
data class FieldInfo(
    val id: String,
    val companyId: String,
    val name: String,
    val sport: Sport,
    val surface: Surface,
    val isIndoor: Boolean,
    val hasLighting: Boolean,
    val playersPerSide: Int? = null,
    val description: String? = null,
    val basePriceCents: Int,
    val currency: String,
    val photos: List<FieldPhoto> = emptyList(),
    val isActive: Boolean = true,
)
