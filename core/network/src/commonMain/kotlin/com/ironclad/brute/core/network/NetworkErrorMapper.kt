package com.ironclad.brute.core.network

import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.utils.io.errors.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException

private object HttpStatusCode {
    const val NOT_FOUND = 404
    const val SERVER_ERROR_START = 500
    const val SERVER_ERROR_END = 599
}

fun Throwable.toUserFriendlyMessage(): String = when (this) {

    is CancellationException -> throw this

    is HttpRequestTimeoutException,
    is ConnectTimeoutException,
    is SocketTimeoutException ->
        "Connection timed out. Please try again."

    is ResponseException -> when (response.status.value) {
        HttpStatusCode.NOT_FOUND ->
            "Requested data could not be found."

        in HttpStatusCode.SERVER_ERROR_START..HttpStatusCode.SERVER_ERROR_END ->
            "Server is temporarily unavailable. Please try again later."

        else -> "Something went wrong. Please try again."
    }

    is SerializationException ->
        "Unable to process server response. Please try again later."

    is IOException ->
        "Network error occurred. Please check your connection and try again."

    else -> "Something went wrong. Please try again."
}