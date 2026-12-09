package com.sportspot.app.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Why a venue is recommended. Reasons added by newer servers decode as null and are not shown. */
@Serializable
data class Recommendation(
    val reason: RecommendationReason? = null,
    val sport: Sport? = null,
)

@Serializable
enum class RecommendationReason {
    @SerialName("played_here") PLAYED_HERE,
    @SerialName("your_sport") YOUR_SPORT,
    @SerialName("your_times") YOUR_TIMES,
    @SerialName("nearby") NEARBY,
    @SerialName("top_rated") TOP_RATED,
    @SerialName("popular") POPULAR,
}
