package com.ironclad.brute.core.analytics

object AnalyticsConstants {
    const val EVENT_PROFILE_OPENED = "profile_opened"
    const val PARAM_SOURCE = "source"
    const val SOURCE_HOME = "home"
    const val SOURCE_SEARCH = "search"
    const val SOURCE_UNKNOWN = "unknown"

    const val EVENT_STUDENT_SEARCH_COMPLETED = "student_search_completed"
    const val PARAM_RESULT_COUNT_BUCKET = "result_count_bucket"
    const val BUCKET_ZERO = "0"
    const val BUCKET_1_5 = "1_5"
    const val BUCKET_6_PLUS = "6_plus"
    private const val SMALL_RESULT_BUCKET_MAX = 5

    fun normalizeProfileSource(source: String): String = when (source) {
        SOURCE_HOME, SOURCE_SEARCH -> source
        else -> SOURCE_UNKNOWN
    }

    fun resultCountBucket(count: Int): String = when {
        count <= 0 -> BUCKET_ZERO
        count <= SMALL_RESULT_BUCKET_MAX -> BUCKET_1_5
        else -> BUCKET_6_PLUS
    }
}

interface AnalyticsTracker {
    fun logProfileOpened(source: String)
    fun logStudentSearchCompleted(resultCountBucket: String)
}
