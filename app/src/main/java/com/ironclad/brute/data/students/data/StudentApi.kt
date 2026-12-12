package com.ironclad.brute.data.students.data

import android.annotation.SuppressLint
import com.ironclad.brute.data.students.domain.model.Student
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class StudentListResponse(
    val students: List<Student>,
    val hasMore: Boolean
)

interface StudentApi {

    @GET("students")
    suspend fun getAllStudents(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): StudentListResponse

    @GET("students/search")
    suspend fun searchStudents(
        @Query("q") query: String
    ): List<Student>

    @GET("students/{id}")
    suspend fun getStudentById(
        @Path("id") id: Int
    ): Student
}
