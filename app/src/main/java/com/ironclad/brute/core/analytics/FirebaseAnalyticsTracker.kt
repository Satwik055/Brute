package com.ironclad.brute.core.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

class FirebaseAnalyticsTracker(
    context: Context
) : AnalyticsTracker {

    private val firebaseAnalytics = FirebaseAnalytics.getInstance(context.applicationContext)

    override fun logProfileOpened(source: String) {
        val bundle = Bundle().apply {
            putString(
                AnalyticsConstants.PARAM_SOURCE,
                AnalyticsConstants.normalizeProfileSource(source)
            )
        }
        firebaseAnalytics.logEvent(AnalyticsConstants.EVENT_PROFILE_OPENED, bundle)
    }

    override fun logStudentSearchCompleted(resultCountBucket: String) {
        val bundle = Bundle().apply {
            putString(AnalyticsConstants.PARAM_RESULT_COUNT_BUCKET, resultCountBucket)
        }
        firebaseAnalytics.logEvent(AnalyticsConstants.EVENT_STUDENT_SEARCH_COMPLETED, bundle)
    }
}
