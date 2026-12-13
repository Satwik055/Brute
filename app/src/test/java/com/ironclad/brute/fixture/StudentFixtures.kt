package com.ironclad.brute.fixture

import com.ironclad.brute.data.students.domain.model.Student

object StudentFixtures {

    val students = listOf(
        Student(
            id = 1,
            studentName = "Aarav Sharma",
            roll = "101"
        ),
        Student(
            id = 2,
            studentName = "Rahul Kumar",
            roll = "102"
        ),
        Student(
            id = 3,
            studentName = "Priya Singh",
            roll = "103"
        ),
        Student(
            id = 4,
            studentName = "Aditya Verma",
            roll = "104"
        )
    )
}