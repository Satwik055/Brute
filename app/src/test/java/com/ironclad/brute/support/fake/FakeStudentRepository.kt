package com.ironclad.brute.support.fake

import com.ironclad.brute.data.students.domain.model.Student
import com.ironclad.brute.data.students.domain.repository.StudentRepository
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class FakeStudentRepository : StudentRepository {

    var students: List<Student> = emptyList()
    var exception: Exception? = null
    var delayMillis: Long = 0

    private suspend fun simulateRequest() {
        delay(delayMillis.milliseconds)
        exception?.let { throw it }
    }

    override suspend fun getAllStudent(): List<Student> {
        simulateRequest()
        return students
    }

    override suspend fun searchStudentByName(
        name: String
    ): List<Student> {
        simulateRequest()

        return students.filter {
            it.studentName.orEmpty().contains(
                name,
                ignoreCase = true
            )
        }
    }

    override suspend fun getStudentById(id: Int): Student {
        simulateRequest()

        return students.firstOrNull { it.id == id }
            ?: throw NoSuchElementException("Student not found")
    }
}