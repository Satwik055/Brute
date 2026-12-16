package com.ironclad.brute.support.fake

import com.ironclad.brute.core.analytics.AnalyticsTracker

class FakeAnalyticsTracker : AnalyticsTracker {
    val profileOpenedSources = mutableListOf<String>()
    val searchCompletedBuckets = mutableListOf<String>()

    override fun logProfileOpened(source: String) {
        profileOpenedSources.add(source)
    }

    override fun logStudentSearchCompleted(resultCountBucket: String) {
        searchCompletedBuckets.add(resultCountBucket)
    }
}
