package com.ironclad.brute.core.errors

import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

fun Throwable.toUserFriendlyMessage(): String = when (this) {
    is UnknownHostException,
    is ConnectException,
    is NoRouteToHostException -> "No internet connection"

    is SocketTimeoutException -> "Connection timed out. Please try again."

    is IOException -> "Network error occurred. Please check your connection and try again."

    is HttpException -> when (code()) {
        404 -> "Requested data could not be found."
        in 500..599 -> "Server is temporarily unavailable. Please try again later."
        else -> "Something went wrong. Please try again."
    }

    is SerializationException -> "Unable to process server response. Please try again later."

    else -> "Something went wrong. Please try again."
}