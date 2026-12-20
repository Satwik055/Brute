package com.ironclad.brute.core.data

import com.ironclad.brute.core.model.Student
import com.ironclad.brute.core.network.StudentApi

class RetrofitStudentRepositoryImpl(
        private val api: StudentApi
) : StudentRepository {

    override suspend fun searchStudentByName(name: String): List<Student> = api.searchStudents(name)

    override suspend fun getAllStudent(): List<Student> =
        api.getAllStudents(page = 1, limit = 100).students

    override suspend fun getStudentById(id: Int): Student = api.getStudentById(id)
}
