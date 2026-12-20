package com.ironclad.brute.core.network

import com.ironclad.brute.core.model.Student
import kotlinx.serialization.Serializable

@Serializable
data class StudentListResponse(
    val students: List<Student>,
    val hasMore: Boolean
)

interface StudentApi {

    suspend fun getAllStudents(
        page: Int = 1,
        limit: Int = 20
    ): StudentListResponse

    suspend fun searchStudents(query: String): List<Student>

    suspend fun getStudentById(id: Int): Student
}