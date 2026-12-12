package com.ironclad.brute.data.students.data

import android.util.Log
import com.ironclad.brute.core.utils.Constants
import com.ironclad.brute.data.students.domain.model.Student
import com.ironclad.brute.data.students.domain.repository.StudentRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class RetrofitStudentRepositoryImpl : StudentRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val loggingInterceptor = HttpLoggingInterceptor { message ->
        Log.d("RetrofitStudentRepo", message)
    }.apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val api = Retrofit.Builder()
        .baseUrl(Constants.STUDENT_SERVICE_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(StudentApi::class.java)

    override suspend fun searchStudentByName(name: String): List<Student> {
        Log.d("RetrofitStudentRepo", "Searching for: $name")
        val results = api.searchStudents(name)
        Log.d("RetrofitStudentRepo", "Search results: ${results.size}")
        return results
    }

    override suspend fun getAllStudent(): List<Student> {
        Log.d("RetrofitStudentRepo", "Fetching all students")
        val response = api.getAllStudents(page = 1, limit = 100)
        Log.d("RetrofitStudentRepo", "Fetched students: ${response.students.size}")
        return response.students
    }

    override suspend fun getStudentById(id: Int): Student {
        Log.d("RetrofitStudentRepo", "Fetching student by id: $id")
        val student = api.getStudentById(id)
        Log.d("RetrofitStudentRepo", "Fetched student: ${student.studentName}")
        return student
    }
}
