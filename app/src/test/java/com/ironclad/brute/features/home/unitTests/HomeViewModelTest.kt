package com.ironclad.brute.features.home.unitTests

import com.ironclad.brute.features.home.HomeViewModel
import com.ironclad.brute.support.fake.FakeCrashReporter
import com.ironclad.brute.support.fake.FakeStudentRepository
import com.ironclad.brute.support.fixture.StudentFixtures
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var fakeRepository: FakeStudentRepository
    private lateinit var fakeCrashReporter: FakeCrashReporter

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeStudentRepository()
        fakeCrashReporter = FakeCrashReporter()
    }

    @Test
    fun fetchStudents_onSuccess_updatesStudentList() = runTest {
        // Arrange
        val expectedStudents = StudentFixtures.students
        fakeRepository.students = expectedStudents

        // Act
        val viewModel = HomeViewModel(fakeRepository, fakeCrashReporter)
        advanceUntilIdle()

        // Assert
        val state = viewModel.allStudentState.value

        assertEquals(expectedStudents, state.student)
        assertFalse(state.isLoading)
        assertTrue(state.error.isEmpty())
        assertTrue(fakeCrashReporter.recordedExceptions.isEmpty())
        assertEquals(listOf("Fetching all students"), fakeCrashReporter.logs)
        assertEquals(
            expectedStudents.size.toString(),
            fakeCrashReporter.customKeys["home_student_count"]
        )
    }

    @Test
    fun fetchStudents_onFailure_updatesErrorState() = runTest {
        // Arrange
        val expectedError = "Something went wrong. Please try again."
        val expectedException = Exception("Network error")
        fakeRepository.exception = expectedException

        // Act
        val viewModel = HomeViewModel(fakeRepository, fakeCrashReporter)
        advanceUntilIdle()

        // Assert
        val state = viewModel.allStudentState.value

        assertEquals(expectedError, state.error)
        assertFalse(state.isLoading)
        assertTrue(state.student.isEmpty())
        assertEquals(listOf(expectedException), fakeCrashReporter.recordedExceptions)
    }

    @Test
    fun fetchStudents_setsLoadingState() = runTest {
        // Arrange
        fakeRepository.delayMillis = 1000

        // Act
        val viewModel = HomeViewModel(fakeRepository, fakeCrashReporter)
        runCurrent()

        // Assert
        assertTrue(viewModel.allStudentState.value.isLoading)

        // Complete pending coroutine work
        advanceUntilIdle()
    }

    @Test
    fun retry_afterFailure_fetchesStudentsAndClearsError() = runTest {
        fakeRepository.exception = Exception("Network error")
        val viewModel = HomeViewModel(fakeRepository, fakeCrashReporter)
        advanceUntilIdle()
        assertFalse(viewModel.allStudentState.value.error.isEmpty())

        fakeRepository.exception = null
        fakeRepository.students = StudentFixtures.students

        viewModel.retry()
        advanceUntilIdle()

        val state = viewModel.allStudentState.value
        assertEquals(StudentFixtures.students, state.student)
        assertFalse(state.isLoading)
        assertTrue(state.error.isEmpty())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
}
