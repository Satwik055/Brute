package com.ironclad.brute.core.logging

import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics

class FirebaseCrashReporter : CrashReporter {
    private val crashlytics get() = FirebaseCrashlytics.getInstance()

    override fun log(message: String) {
        Log.d("FirebaseCrashReporter", message)
        crashlytics.log(message)
    }

    override fun setCustomKey(key: String, value: String) {
        Log.d("FirebaseCrashReporter", "Key[$key]=$value")
        crashlytics.setCustomKey(key, value)
    }

    override fun recordException(throwable: Throwable) {
        Log.e("FirebaseCrashReporter", throwable.message ?: "Non-fatal exception", throwable)
        crashlytics.recordException(throwable)
    }
}
