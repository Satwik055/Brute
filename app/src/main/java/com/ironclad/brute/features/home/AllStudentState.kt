package com.ironclad.brute.features.home

import com.ironclad.brute.core.model.Student

data class AllStudentState(
    val isLoading: Boolean = false,
    val error: String = "",
    val student: List<Student> = emptyList()
)
