package com.sportspot.app.core.data

import com.sportspot.app.core.model.Page
import com.sportspot.app.core.model.Review
import com.sportspot.app.core.model.ReviewSort
import com.sportspot.app.core.model.ReviewSummary
import com.sportspot.app.core.network.ApiResult
import com.sportspot.app.core.network.apiCall
import com.sportspot.app.core.network.api.ReplyRequest
import com.sportspot.app.core.network.api.ReviewApi
import com.sportspot.app.core.network.api.ReviewRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReviewRepository @Inject constructor(private val api: ReviewApi) {
    suspend fun list(companyId: String, sort: ReviewSort, page: Int): ApiResult<Page<Review>> =
        apiCall { api.list(companyId, sort.apiValue, page) }

    suspend fun summary(companyId: String): ApiResult<ReviewSummary> = apiCall { api.summary(companyId) }

    suspend fun save(companyId: String, rating: Int, comment: String?): ApiResult<Review> =
        apiCall { api.upsert(companyId, ReviewRequest(rating, comment?.trim()?.ifBlank { null })) }

    suspend fun deleteMine(companyId: String): ApiResult<Unit> = apiCall { api.deleteMine(companyId) }

    suspend fun reply(reviewId: String, text: String?): ApiResult<Review> = apiCall {
        if (text.isNullOrBlank()) api.deleteReply(reviewId) else api.reply(reviewId, ReplyRequest(text.trim()))
    }
}
