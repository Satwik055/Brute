package com.ironclad.brute.features.detail.unitTests

import com.ironclad.brute.features.detail.DetailScreenViewModel
import com.ironclad.brute.support.fake.FakeCrashReporter
import com.ironclad.brute.support.fake.FakeStudentRepository
import com.ironclad.brute.support.fixture.StudentFixtures
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertNull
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
class DetailScreenViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var fakeRepository: FakeStudentRepository
    private lateinit var fakeCrashReporter: FakeCrashReporter
    private lateinit var viewModel: DetailScreenViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeStudentRepository()
        fakeCrashReporter = FakeCrashReporter()
        viewModel = DetailScreenViewModel(fakeRepository, fakeCrashReporter)
    }

    @Test
    fun getStudentById_onSuccess_updatesStudentState() = runTest {
        val expectedStudent = StudentFixtures.normalDetailStudent
        fakeRepository.students = listOf(expectedStudent)

        viewModel.getStudentById(expectedStudent.id)
        advanceUntilIdle()

        val state = viewModel.detailScreenState.value
        assertEquals(expectedStudent, state.student)
        assertFalse(state.isLoading)
        assertTrue(state.error.isEmpty())
        assertTrue(fakeCrashReporter.recordedExceptions.isEmpty())
        assertEquals(
            listOf("Fetching student detail (id=${expectedStudent.id})"),
            fakeCrashReporter.logs
        )
        assertEquals(expectedStudent.id.toString(), fakeCrashReporter.customKeys["student_id"])
    }

    @Test
    fun getStudentById_onFailure_updatesErrorState() = runTest {
        val expectedError = "Something went wrong. Please try again."
        val expectedException = Exception("Network error")
        fakeRepository.exception = expectedException

        viewModel.getStudentById(1)
        advanceUntilIdle()

        val state = viewModel.detailScreenState.value
        assertEquals(expectedError, state.error)
        assertFalse(state.isLoading)
        assertNull(state.student)
        assertEquals(listOf(expectedException), fakeCrashReporter.recordedExceptions)
    }

    @Test
    fun getStudentById_onNullMessageException_usesFallbackError() = runTest {
        fakeRepository.exception = Exception()

        viewModel.getStudentById(1)
        advanceUntilIdle()

        val state = viewModel.detailScreenState.value
        assertEquals("Something went wrong. Please try again.", state.error)
        assertFalse(state.isLoading)
        assertNull(state.student)
    }

    @Test
    fun getStudentById_setsLoadingState() = runTest {
        fakeRepository.delayMillis = 1000
        fakeRepository.students = listOf(StudentFixtures.normalDetailStudent)

        viewModel.getStudentById(StudentFixtures.normalDetailStudent.id)
        runCurrent()

        assertTrue(viewModel.detailScreenState.value.isLoading)

        advanceUntilIdle()
    }

    @Test
    fun retry_afterFailure_fetchesStudentAndClearsError() = runTest {
        val expectedStudent = StudentFixtures.normalDetailStudent
        fakeRepository.exception = Exception("Network error")

        viewModel.getStudentById(expectedStudent.id)
        advanceUntilIdle()
        assertFalse(viewModel.detailScreenState.value.error.isEmpty())

        fakeRepository.exception = null
        fakeRepository.students = listOf(expectedStudent)

        viewModel.retry()
        advanceUntilIdle()

        val state = viewModel.detailScreenState.value
        assertEquals(expectedStudent, state.student)
        assertFalse(state.isLoading)
        assertTrue(state.error.isEmpty())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
}
