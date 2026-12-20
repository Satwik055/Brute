package com.ironclad.brute.core.data.integrationTests

import com.ironclad.brute.core.data.RetrofitStudentRepositoryImpl
import com.ironclad.brute.core.data.fixture.JsonFixtureLoader
import com.ironclad.brute.core.network.StudentApiFactory
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.fail
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException

class StudentRepositoryIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var repository: RetrofitStudentRepositoryImpl

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        val api = StudentApiFactory().create(
            baseUrl = mockWebServer.url("/").toString()
        )

        repository = RetrofitStudentRepositoryImpl(api)
    }

    @Test
    fun getAllStudent_returnsStudentList() = runTest {
        // Arrange
        val response = JsonFixtureLoader.load(
            "fixtures/students/get_all_students_success.json"
        )

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(response)
        )

        // Act
        val students = repository.getAllStudent()

        // Assert
        assertEquals(1, students.size)
        assertEquals(1, students.first().id)
        assertEquals("Rahul Kumar", students.first().studentName)

        val request = mockWebServer.takeRequest()

        assertEquals("GET", request.method)
        assertEquals("/students?page=1&limit=100", request.path)
    }

    @Test
    fun searchStudentByName_returnsMatchingStudents() = runTest {
        // Arrange
        val query = "Rahul"
        val response = JsonFixtureLoader.load(
            "fixtures/students/search_students_success.json"
        )

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(response)
        )

        // Act
        val students = repository.searchStudentByName(query)

        // Assert
        assertEquals(1, students.size)
        assertEquals(1, students.first().id)
        assertEquals("Rahul Kumar", students.first().studentName)

        val request = mockWebServer.takeRequest()

        assertEquals("GET", request.method)
        assertEquals("/students/search", request.requestUrl?.encodedPath)
        assertEquals(query, request.requestUrl?.queryParameter("q"))
    }

    @Test
    fun getStudentById_returnsStudent() = runTest {
        // Arrange
        val studentId = 1
        val response = JsonFixtureLoader.load(
            "fixtures/students/get_student_by_id_success.json"
        )

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(response)
        )

        // Act
        val student = repository.getStudentById(studentId)

        // Assert
        assertEquals(studentId, student.id)
        assertEquals("Rahul Kumar", student.studentName)

        val request = mockWebServer.takeRequest()

        assertEquals("GET", request.method)
        assertEquals("/students/$studentId", request.path)
    }

    @Test
    fun getAllStudent_onHttpError_throwsException() = runTest {
        // Arrange
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(500)
        )

        // Act and Assert
        try {
            repository.getAllStudent()
            fail("Expected HttpException")
        } catch (exception: HttpException) {
            assertEquals(500, exception.code())
        }
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }
}
