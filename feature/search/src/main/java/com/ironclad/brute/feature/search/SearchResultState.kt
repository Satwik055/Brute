package com.ironclad.brute.feature.search

import com.ironclad.brute.core.model.Student

data class SearchResultState(
    val student: List<Student> = emptyList(),
    val error: String = "",
    val isLoading: Boolean = false,
    val canRetry: Boolean = false,
    val completedSearchId: Long = 0L
)
