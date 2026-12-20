package com.ironclad.brute.core.network.unitTests

import com.ironclad.brute.core.network.toUserFriendlyMessage
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import junit.framework.TestCase.assertEquals
import kotlinx.serialization.SerializationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class ErrorMapperTest {

    private fun httpException(code: Int): HttpException {
        val body = "".toResponseBody("application/json".toMediaType())
        return HttpException(Response.error<Any>(code, body))
    }

    @Test
    fun toUserFriendlyMessage_noInternetExceptions_returnsNoInternetMessage() {
        val expected = "No internet connection"
        assertEquals(expected, UnknownHostException().toUserFriendlyMessage())
        assertEquals(expected, ConnectException().toUserFriendlyMessage())
        assertEquals(expected, NoRouteToHostException().toUserFriendlyMessage())
    }

    @Test
    fun toUserFriendlyMessage_socketTimeoutException_returnsTimeoutMessage() {
        assertEquals(
            "Connection timed out. Please try again.",
            SocketTimeoutException().toUserFriendlyMessage()
        )
    }

    @Test
    fun toUserFriendlyMessage_ioException_returnsNetworkErrorMessage() {
        assertEquals(
            "Network error occurred. Please check your connection and try again.",
            IOException().toUserFriendlyMessage()
        )
    }

    @Test
    fun toUserFriendlyMessage_http404_returnsNotFoundMessage() {
        assertEquals(
            "Requested data could not be found.",
            httpException(404).toUserFriendlyMessage()
        )
    }

    @Test
    fun toUserFriendlyMessage_http5xx_returnsServerUnavailableMessage() {
        val expected = "Server is temporarily unavailable. Please try again later."
        assertEquals(expected, httpException(500).toUserFriendlyMessage())
        assertEquals(expected, httpException(503).toUserFriendlyMessage())
    }

    @Test
    fun toUserFriendlyMessage_httpOther_returnsGenericMessage() {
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
}
