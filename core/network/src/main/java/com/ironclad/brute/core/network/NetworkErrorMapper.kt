package com.ironclad.brute.core.network

import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

private object HttpStatusCode {
    const val NOT_FOUND = 404
    const val SERVER_ERROR_START = 500
    const val SERVER_ERROR_END = 599
}

fun Throwable.toUserFriendlyMessage(): String = when (this) {
    is UnknownHostException,
    is ConnectException,
    is NoRouteToHostException -> "No internet connection"

    is SocketTimeoutException -> "Connection timed out. Please try again."

    is IOException -> "Network error occurred. Please check your connection and try again."

    is HttpException -> when (code()) {
        HttpStatusCode.NOT_FOUND -> "Requested data could not be found."
        in HttpStatusCode.SERVER_ERROR_START..HttpStatusCode.SERVER_ERROR_END ->
            "Server is temporarily unavailable. Please try again later."
        else -> "Something went wrong. Please try again."
    }

    is SerializationException -> "Unable to process server response. Please try again later."

    else -> "Something went wrong. Please try again."
}
