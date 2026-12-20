package com.ironclad.brute.feature.detail

import com.ironclad.brute.core.model.Student

data class DetailScreenState(
    val student: Student? = null,
    val error: String = "",
    val isLoading: Boolean = false
)
