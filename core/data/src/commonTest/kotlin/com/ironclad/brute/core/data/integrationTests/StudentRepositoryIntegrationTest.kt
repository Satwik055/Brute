package com.ironclad.brute.core.data.integrationTests

import com.ironclad.brute.core.data.RetrofitStudentRepositoryImpl
import com.ironclad.brute.core.data.fixture.StudentJsonFixtures
import com.ironclad.brute.core.network.StudentApiFactory
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class StudentRepositoryIntegrationTest {

    private var lastRequest: HttpRequestData? = null

    private fun createRepository(
        status: HttpStatusCode = HttpStatusCode.OK,
        body: String = ""
    ): RetrofitStudentRepositoryImpl {
        lastRequest = null
        val engine = MockEngine { request ->
            lastRequest = request
            respond(
                content = body,
                status = status,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        val api = StudentApiFactory().create(
            baseUrl = "https://example.com/",
            engine = engine
        )
        return RetrofitStudentRepositoryImpl(api)
    }

    @Test
    fun getAllStudent_returnsStudentList() = runTest {
        val repository = createRepository(body = StudentJsonFixtures.GET_ALL_STUDENTS_SUCCESS)

        val students = repository.getAllStudent()

        assertEquals(1, students.size)
        assertEquals(1, students.first().id)
        assertEquals("Rahul Kumar", students.first().studentName)

        val request = checkNotNull(lastRequest)
        assertEquals(HttpMethod.Get, request.method)
        assertEquals("/students", request.url.encodedPath)
        assertEquals("1", request.url.parameters["page"])
        assertEquals("100", request.url.parameters["limit"])
    }

    @Test
    fun searchStudentByName_returnsMatchingStudents() = runTest {
        val query = "Rahul"
        val repository = createRepository(body = StudentJsonFixtures.SEARCH_STUDENTS_SUCCESS)

        val students = repository.searchStudentByName(query)

        assertEquals(1, students.size)
        assertEquals(1, students.first().id)
        assertEquals("Rahul Kumar", students.first().studentName)

        val request = checkNotNull(lastRequest)
        assertEquals(HttpMethod.Get, request.method)
        assertEquals("/students/search", request.url.encodedPath)
        assertEquals(query, request.url.parameters["q"])
    }

    @Test
    fun getStudentById_returnsStudent() = runTest {
        val studentId = 1
        val repository = createRepository(body = StudentJsonFixtures.GET_STUDENT_BY_ID_SUCCESS)

        val student = repository.getStudentById(studentId)

        assertEquals(studentId, student.id)
        assertEquals("Rahul Kumar", student.studentName)

        val request = checkNotNull(lastRequest)
        assertEquals(HttpMethod.Get, request.method)
        assertEquals("/students/$studentId", request.url.encodedPath)
    }

    @Test
    fun getAllStudent_onHttpError_throwsException() = runTest {
        val repository = createRepository(status = HttpStatusCode.InternalServerError)

        val exception = assertFailsWith<ResponseException> {
            repository.getAllStudent()
        }
        assertEquals(500, exception.response.status.value)
    }
}
