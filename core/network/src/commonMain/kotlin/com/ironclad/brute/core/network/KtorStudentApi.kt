package com.ironclad.brute.core.network

import com.ironclad.brute.core.model.Student
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class KtorStudentApi(
    private val client: HttpClient
) : StudentApi {

    override suspend fun getAllStudents(
        page: Int,
        limit: Int
    ): StudentListResponse {
        return client.get("students") {
            parameter("page", page)
            parameter("limit", limit)
        }.body()
    }

    override suspend fun searchStudents(
        query: String
    ): List<Student> {
        return client.get("students/search") {
            parameter("q", query)
        }.body()
    }

    override suspend fun getStudentById(
        id: Int
    ): Student {
        return client.get("students/$id").body()
    }
}