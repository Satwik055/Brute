package com.ironclad.brute.support.fake

import com.ironclad.brute.core.logging.CrashReporter

class FakeCrashReporter : CrashReporter {
    val logs = mutableListOf<String>()
    val customKeys = mutableMapOf<String, String>()
    val recordedExceptions = mutableListOf<Throwable>()

    override fun log(message: String) {
        logs.add(message)
    }

    override fun setCustomKey(key: String, value: String) {
        customKeys[key] = value
    }

    override fun recordException(throwable: Throwable) {
        recordedExceptions.add(throwable)
    }
}
