package com.ironclad.brute.core.data

import com.ironclad.brute.core.model.Student


interface StudentRepository {

    suspend fun searchStudentByName(name: String): List<Student>

    suspend fun getAllStudent(): List<Student>

    suspend fun getStudentById(id: Int): Student
}
