package com.ironclad.brute.core.logging

interface CrashReporter {
    fun log(message: String)
    fun setCustomKey(key: String, value: String)
    fun recordException(throwable: Throwable)
}
