package com.ironclad.brute.core.network.unitTests

import com.ironclad.brute.core.network.toUserFriendlyMessage
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ResponseException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.utils.io.errors.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ErrorMapperTest {

    private suspend fun httpException(code: Int): ResponseException {
        val client = HttpClient(MockEngine {
            respond("", HttpStatusCode.fromValue(code))
        }) {
            expectSuccess = true
        }

        return try {
            assertFailsWith<ResponseException> {
                client.get("https://example.com")
            }
        } finally {
            client.close()
        }
    }

    @Test
    fun toUserFriendlyMessage_socketTimeoutException_returnsTimeoutMessage() {
        assertEquals(
            "Connection timed out. Please try again.",
            SocketTimeoutException("Timeout").toUserFriendlyMessage()
        )
    }

    @Test
    fun toUserFriendlyMessage_ioException_returnsNetworkErrorMessage() {
        assertEquals(
            "Network error occurred. Please check your connection and try again.",
            IOException("Network failure").toUserFriendlyMessage()
        )
    }

    @Test
    fun toUserFriendlyMessage_http404_returnsNotFoundMessage() = runTest {
        assertEquals(
            "Requested data could not be found.",
            httpException(404).toUserFriendlyMessage()
        )
    }

    @Test
    fun toUserFriendlyMessage_http5xx_returnsServerUnavailableMessage() = runTest {
        val expected = "Server is temporarily unavailable. Please try again later."

        assertEquals(expected, httpException(500).toUserFriendlyMessage())
        assertEquals(expected, httpException(503).toUserFriendlyMessage())
    }

    @Test
    fun toUserFriendlyMessage_httpOther_returnsGenericMessage() = runTest {
        assertEquals(
            "Something went wrong. Please try again.",
            httpException(400).toUserFriendlyMessage()
        )
    }

    @Test
    fun toUserFriendlyMessage_serializationException_returnsSerializationMessage() {
        assertEquals(
            "Unable to process server response. Please try again later.",
            SerializationException("Bad JSON").toUserFriendlyMessage()
        )
    }

    @Test
    fun toUserFriendlyMessage_unknownException_returnsFallbackMessage() {
        assertEquals(
            "Something went wrong. Please try again.",
            IllegalStateException("Unexpected").toUserFriendlyMessage()
        )
    }

    @Test
    fun toUserFriendlyMessage_cancellationException_isRethrown() {
        assertFailsWith<CancellationException> {
            CancellationException("Cancelled").toUserFriendlyMessage()
        }
    }
}