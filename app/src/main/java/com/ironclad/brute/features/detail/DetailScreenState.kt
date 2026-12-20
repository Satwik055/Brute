package com.ironclad.brute.features.detail

import com.ironclad.brute.core.model.Student

data class DetailScreenState(
    val student: Student? = null,
    val error: String = "",
    val isLoading: Boolean = false
)
