package com.ironclad.brute.core.logging

import cocoapods.FirebaseCrashlytics.FIRCrashlytics
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSError
import platform.Foundation.NSLocalizedDescriptionKey
import platform.Foundation.NSLog

@OptIn(ExperimentalForeignApi::class)
class FirebaseCrashReporter : CrashReporter {

    private val crashlytics
        get() = FIRCrashlytics.crashlytics()

    override fun log(message: String) {
        NSLog("%@", message)
        crashlytics.log(message)
    }

    override fun setCustomKey(key: String, value: String) {
        NSLog("%@", "Key[$key]=$value")
        crashlytics.setCustomValue(value, forKey = key)
    }

    override fun recordException(throwable: Throwable) {
        NSLog("%@", throwable.stackTraceToString())

        val error = NSError(
            domain = throwable::class.simpleName
                ?: "KotlinException",
            code = 0,
            userInfo = mapOf(
                NSLocalizedDescriptionKey to
                    throwable.stackTraceToString()
            )
        )

        crashlytics.recordError(error)
    }
}