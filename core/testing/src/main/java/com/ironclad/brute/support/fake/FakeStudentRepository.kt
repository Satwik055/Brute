package com.ironclad.brute.support.fake

import com.ironclad.brute.core.data.StudentRepository
import com.ironclad.brute.core.model.Student
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay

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

    override suspend fun searchStudentByName(name: String): List<Student> {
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
