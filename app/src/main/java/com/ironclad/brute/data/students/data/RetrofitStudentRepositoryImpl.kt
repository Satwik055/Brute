package com.ironclad.brute.data.students.data

import com.ironclad.brute.core.utils.Constants
import com.ironclad.brute.data.students.domain.model.Student
import com.ironclad.brute.data.students.domain.repository.StudentRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class RetrofitStudentRepositoryImpl(
    private val baseUrl: String = Constants.STUDENT_SERVICE_BASE_URL
) : StudentRepository {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val api = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(StudentApi::class.java)

    override suspend fun searchStudentByName(name: String): List<Student> {
        return api.searchStudents(name)
    }

    override suspend fun getAllStudent(): List<Student> {
        return api.getAllStudents(page = 1, limit = 100).students
    }

    override suspend fun getStudentById(id: Int): Student {
        return api.getStudentById(id)
    }
}
