package com.ironclad.brute.support.fake

import com.ironclad.brute.core.logging.CrashReporter

class FakeCrashReporter : CrashReporter {
    val recordedExceptions = mutableListOf<Throwable>()

    override fun recordException(throwable: Throwable) {
        recordedExceptions.add(throwable)
    }
}
