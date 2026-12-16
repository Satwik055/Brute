package com.ironclad.brute.core.logging

import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics

class FirebaseCrashReporter : CrashReporter {
    override fun recordException(throwable: Throwable) {
        Log.e("FirebaseCrashReporter", throwable.message ?: "Non-fatal exception", throwable)
        FirebaseCrashlytics.getInstance().recordException(throwable)
    }
}