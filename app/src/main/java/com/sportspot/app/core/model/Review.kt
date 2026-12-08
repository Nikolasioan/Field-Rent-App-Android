package com.sportspot.app.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class ReviewSort(val apiValue: String) {
    @SerialName("newest") NEWEST("newest"),
    @SerialName("highest") HIGHEST("highest"),
    @SerialName("lowest") LOWEST("lowest"),
}

@Serializable
data class Review(
    val id: String,
    val companyId: String,
    val rating: Int,
    val comment: String? = null,
    val authorName: String,
    val createdAt: String,
    val updatedAt: String,
    val ownerReply: String? = null,
    val ownerRepliedAt: String? = null,
    val isMine: Boolean,
)

@Serializable
data class ReviewSummary(
    val ratingAvg: Double,
    val ratingCount: Int,
    val distribution: Map<Int, Int>,
    val myReview: Review? = null,
    val canReview: Boolean,
)
