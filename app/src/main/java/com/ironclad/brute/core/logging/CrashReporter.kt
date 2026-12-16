package com.ironclad.brute.core.logging

interface CrashReporter {

    fun recordException(throwable: Throwable)
}