package com.ironclad.brute.core.analytics


interface AnalyticsTracker {
    fun logProfileOpened(source: String)
    fun logStudentSearchCompleted(resultCountBucket: String)
}
