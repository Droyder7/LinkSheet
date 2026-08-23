package fe.linksheet.module.raindrop

import fe.std.result.isFailure
import fe.std.result.tryCatch
import io.ktor.client.*
import io.ktor.client.call.body
import io.ktor.client.plugins.timeout
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*

class RaindropApiException(val statusCode: Int? = null) : Exception(
    statusCode?.let { "Raindrop API returned HTTP $it" } ?: "Raindrop API request failed"
)

// Serialized as an empty JSON object, which makes Raindrop parse title and cover from the link
private data object PleaseParse

private data class RaindropCreateBody(val link: String, val pleaseParse: PleaseParse = PleaseParse)

private data class RaindropStatusBody(val result: Boolean? = null)

private data class RaindropItemBody(val _id: Long? = null)

private data class RaindropCreateResponse(val item: RaindropItemBody? = null, val result: Boolean? = null)

private data class RaindropUserBody(val result: Boolean? = null, val user: RaindropUser? = null)

private data class RaindropUser(val name: String? = null, val email: String? = null)

class RaindropApi(private val httpClient: HttpClient) {
    companion object {
        private const val API_BASE_URL = "https://api.raindrop.io"

        // The shared client uses an infinite request timeout, so cap Raindrop calls per request
        private const val REQUEST_TIMEOUT_MS = 15_000L
    }

    suspend fun createBookmark(token: String, url: String): Result<Long> {
        val response = tryCatch {
            httpClient.post(urlString = "$API_BASE_URL/rest/v1/raindrop") {
                contentType(ContentType.Application.Json)
                header("Authorization", "Bearer $token")
                timeout { requestTimeoutMillis = REQUEST_TIMEOUT_MS }
                setBody(RaindropCreateBody(url))
            }
        }

        if (response.isFailure()) {
            return Result.failure(response.exception)
        }

        val value = response.value
        if (!value.status.isSuccess()) {
            return Result.failure(RaindropApiException(value.status.value))
        }

        val body = tryCatch { value.body<RaindropCreateResponse>() }
        if (body.isFailure()) {
            return Result.failure(body.exception)
        }

        val id = body.value.item?._id
        if (body.value.result != true || id == null) {
            return Result.failure(RaindropApiException(value.status.value))
        }

        return Result.success(id)
    }

    suspend fun deleteBookmark(token: String, raindropId: String): Result<Unit> {
        val response = tryCatch {
            httpClient.delete(urlString = "$API_BASE_URL/rest/v1/raindrop/$raindropId") {
                header("Authorization", "Bearer $token")
                timeout { requestTimeoutMillis = REQUEST_TIMEOUT_MS }
            }
        }

        if (response.isFailure()) {
            return Result.failure(response.exception)
        }

        val value = response.value
        if (!value.status.isSuccess()) {
            return Result.failure(RaindropApiException(value.status.value))
        }

        val body = tryCatch { value.body<RaindropStatusBody>() }
        if (body.isFailure()) {
            return Result.failure(body.exception)
        }

        if (body.value.result != true) {
            return Result.failure(RaindropApiException(value.status.value))
        }

        return Result.success(Unit)
    }

    suspend fun verifyToken(token: String): Result<String> {
        val response = tryCatch {
            httpClient.get(urlString = "$API_BASE_URL/rest/v1/user") {
                header("Authorization", "Bearer $token")
                timeout { requestTimeoutMillis = REQUEST_TIMEOUT_MS }
            }
        }

        if (response.isFailure()) {
            return Result.failure(response.exception)
        }

        val value = response.value
        if (!value.status.isSuccess()) {
            return Result.failure(RaindropApiException(value.status.value))
        }

        val body = tryCatch { value.body<RaindropUserBody>() }
        if (body.isFailure()) {
            return Result.failure(body.exception)
        }

        val user = body.value.user
        val name = user?.name ?: user?.email
        if (body.value.result != true || name == null) {
            return Result.failure(RaindropApiException(value.status.value))
        }

        return Result.success(name)
    }
}
