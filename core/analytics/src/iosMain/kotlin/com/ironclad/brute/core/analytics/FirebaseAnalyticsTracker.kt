package com.ironclad.brute.core.analytics

import cocoapods.FirebaseAnalytics.FIRAnalytics
import kotlinx.cinterop.ExperimentalForeignApi

@OptIn(ExperimentalForeignApi::class)
class FirebaseAnalyticsTracker : AnalyticsTracker {

    override fun logProfileOpened(source: String) {
        FIRAnalytics.logEventWithName(
            AnalyticsConstants.EVENT_PROFILE_OPENED,
            parameters = mapOf(
                AnalyticsConstants.PARAM_SOURCE to
                    AnalyticsConstants.normalizeProfileSource(source)
            )
        )
    }

    override fun logStudentSearchCompleted(resultCountBucket: String) {
        FIRAnalytics.logEventWithName(
            AnalyticsConstants.EVENT_STUDENT_SEARCH_COMPLETED,
            parameters = mapOf(
                AnalyticsConstants.PARAM_RESULT_COUNT_BUCKET to
                    resultCountBucket
            )
        )
    }
}