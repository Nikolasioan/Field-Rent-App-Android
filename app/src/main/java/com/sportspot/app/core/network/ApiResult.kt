package com.sportspot.app.core.network

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/** Error as returned by the API: {"error": {"code", "message", "details"}}. */
sealed interface AppError {
    /** The server rejected the request with a readable message. */
    data class Api(
        val status: Int,
        val code: String,
        override val message: String,
        val fieldErrors: Map<String, String> = emptyMap(),
        /** The raw "details" of the error, for the few codes that carry more than field errors. */
        val details: JsonElement? = null,
    ) : AppError

    data object Network : AppError {
        override val message: String? = null
    }

    data object Unauthorized : AppError {
        override val message: String? = null
    }

    data class Unknown(val cause: Throwable) : AppError {
        override val message: String? = null
    }

    val message: String?
}

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Failure(val error: AppError) : ApiResult<Nothing>
}

inline fun <T, R> ApiResult<T>.map(transform: (T) -> R): ApiResult<R> = when (this) {
    is ApiResult.Success -> ApiResult.Success(transform(data))
    is ApiResult.Failure -> this
}

inline fun <T> ApiResult<T>.onSuccess(block: (T) -> Unit): ApiResult<T> {
    if (this is ApiResult.Success) block(data)
    return this
}

inline fun <T> ApiResult<T>.onFailure(block: (AppError) -> Unit): ApiResult<T> {
    if (this is ApiResult.Failure) block(error)
    return this
}

fun <T> ApiResult<T>.getOrNull(): T? = (this as? ApiResult.Success)?.data

@Serializable
private data class ErrorEnvelope(val error: ErrorBody)

@Serializable
private data class ErrorBody(
    val code: String,
    val message: String,
    val details: JsonElement? = null,
)

@Serializable
private data class FieldError(val field: String, val message: String)

private val errorJson = Json { ignoreUnknownKeys = true }

/** Reads the details of an error with code [code] as [T]; null for any other error or shape. */
fun <T> AppError.detailsOf(code: String, serializer: KSerializer<T>): T? {
    val api = this as? AppError.Api ?: return null
    if (api.code != code) return null
    val details = api.details ?: return null
    return runCatching { errorJson.decodeFromJsonElement(serializer, details) }.getOrNull()
}

private val SESSION_ERRORS = setOf("invalid_token", "unauthorized")

/** Runs an API call and converts every failure into a typed [AppError]. Never throws (except cancellation). */
suspend fun <T> apiCall(block: suspend () -> T): ApiResult<T> = try {
    ApiResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    ApiResult.Failure(parseHttpError(e))
} catch (e: IOException) {
    ApiResult.Failure(AppError.Network)
} catch (e: Exception) {
    ApiResult.Failure(AppError.Unknown(e))
}

private fun parseHttpError(e: HttpException): AppError {
    if (e.code() == 401) {
        val body = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
        val parsed = body?.let { runCatching { errorJson.decodeFromString(ErrorEnvelope.serializer(), it) }.getOrNull() }
        // A wrong password or a rejected Google/Facebook sign-in is a 401 too, but with a specific,
        // displayable message. Only an expired or invalid session means "signed out".
        return if (parsed != null && parsed.error.code !in SESSION_ERRORS) {
            AppError.Api(401, parsed.error.code, parsed.error.message)
        } else {
            AppError.Unauthorized
        }
    }
    val body = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
    val envelope = body?.let { runCatching { errorJson.decodeFromString(ErrorEnvelope.serializer(), it) }.getOrNull() }
        ?: return AppError.Api(e.code(), "http_${e.code()}", "")
    val fieldErrors = runCatching {
        envelope.error.details?.let { errorJson.decodeFromJsonElement(ListSerializer(FieldError.serializer()), it) }
            ?.associate { it.field.substringAfterLast('.') to it.message }
    }.getOrNull().orEmpty()
    return AppError.Api(e.code(), envelope.error.code, envelope.error.message, fieldErrors, envelope.error.details)
}
