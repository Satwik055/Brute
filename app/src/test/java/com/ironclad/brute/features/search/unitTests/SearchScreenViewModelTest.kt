package com.ironclad.brute.features.search.unitTests

import com.ironclad.brute.support.fake.FakeCrashReporter
import com.ironclad.brute.support.fake.FakeStudentRepository
import com.ironclad.brute.features.search.SearchScreenViewModel
import com.ironclad.brute.support.fixture.StudentFixtures
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchScreenViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var fakeRepository: FakeStudentRepository
    private lateinit var fakeCrashReporter: FakeCrashReporter
    private lateinit var viewModel: SearchScreenViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeStudentRepository()
        fakeCrashReporter = FakeCrashReporter()
        viewModel = SearchScreenViewModel(fakeRepository, fakeCrashReporter)
    }

    @Test
    fun initialState_isEmptyAndIdle() {
        val state = viewModel.searchResultState.value

        assertEquals("", viewModel.searchText.value)
        assertTrue(state.student.isEmpty())
        assertFalse(state.isLoading)
        assertTrue(state.error.isEmpty())
    }

    @Test
    fun onSearchTextChange_updatesTextAndDebouncesSearch() = runTest(testDispatcher) {
        fakeRepository.students = StudentFixtures.students

        viewModel.onSearchTextChange("Aarav")
        assertEquals("Aarav", viewModel.searchText.value)

        advanceTimeBy(499)
        runCurrent()
        assertTrue(viewModel.searchResultState.value.student.isEmpty())
        assertFalse(viewModel.searchResultState.value.isLoading)

        advanceTimeBy(1)
        advanceUntilIdle()

        val state = viewModel.searchResultState.value
        assertEquals(listOf(StudentFixtures.students.first()), state.student)
        assertFalse(state.isLoading)
        assertTrue(state.error.isEmpty())
        assertEquals("5", fakeCrashReporter.customKeys["search_query_length"])
        assertEquals("1", fakeCrashReporter.customKeys["search_result_count"])
        assertEquals(listOf("Searching students (queryLength=5)"), fakeCrashReporter.logs)
    }

    @Test
    fun onSearchTextChange_rapidTyping_usesLatestQuery() = runTest(testDispatcher) {
        fakeRepository.students = StudentFixtures.students

        viewModel.onSearchTextChange("Rahul")
        advanceTimeBy(300)
        runCurrent()

        viewModel.onSearchTextChange("Priya")
        advanceTimeBy(300)
        runCurrent()
        assertTrue(viewModel.searchResultState.value.student.isEmpty())

        advanceTimeBy(200)
        advanceUntilIdle()

        val state = viewModel.searchResultState.value
        assertEquals(listOf(StudentFixtures.students[2]), state.student)
        assertFalse(state.isLoading)
    }

    @Test
    fun onSearchTextChange_onNoResults_setsNoResultFoundError() = runTest(testDispatcher) {
        fakeRepository.students = StudentFixtures.students

        viewModel.onSearchTextChange("Unknown")
        advanceUntilIdle()

        val state = viewModel.searchResultState.value
        assertEquals("No result found", state.error)
        assertFalse(state.isLoading)
        assertFalse(state.canRetry)
        assertTrue(state.student.isEmpty())
        assertTrue(fakeCrashReporter.recordedExceptions.isEmpty())
        assertEquals("0", fakeCrashReporter.customKeys["search_result_count"])
        assertTrue(fakeCrashReporter.logs.contains("Search returned no results (queryLength=7)"))
    }

    @Test
    fun onSearchTextChange_onBlankQuery_resetsStateToEmpty() = runTest(testDispatcher) {
        fakeRepository.students = StudentFixtures.students

        viewModel.onSearchTextChange("Aarav")
        advanceUntilIdle()
        assertFalse(viewModel.searchResultState.value.student.isEmpty())

        viewModel.onSearchTextChange("   ")
        advanceUntilIdle()

        val state = viewModel.searchResultState.value
        assertTrue(state.student.isEmpty())
        assertFalse(state.isLoading)
        assertTrue(state.error.isEmpty())
    }

    @Test
    fun onSearchTextChange_onFailure_updatesErrorState() = runTest(testDispatcher) {
        val expectedError = "Something went wrong. Please try again."
        val expectedException = Exception("Network error")
        fakeRepository.exception = expectedException

        viewModel.onSearchTextChange("Aarav")
        advanceUntilIdle()

        val state = viewModel.searchResultState.value
        assertEquals(expectedError, state.error)
        assertFalse(state.isLoading)
        assertTrue(state.canRetry)
        assertTrue(state.student.isEmpty())
        assertEquals(listOf(expectedException), fakeCrashReporter.recordedExceptions)
    }

    @Test
    fun onSearchTextChange_onNullMessageException_usesFallbackError() = runTest(testDispatcher) {
        fakeRepository.exception = Exception()

        viewModel.onSearchTextChange("Aarav")
        advanceUntilIdle()

        val state = viewModel.searchResultState.value
        assertEquals("Something went wrong. Please try again.", state.error)
        assertFalse(state.isLoading)
        assertTrue(state.student.isEmpty())
    }

    @Test
    fun onSearchTextChange_setsLoadingStateWhileFetching() = runTest(testDispatcher) {
        fakeRepository.delayMillis = 1000
        fakeRepository.students = StudentFixtures.students

        viewModel.onSearchTextChange("Aarav")
        advanceTimeBy(500)
        runCurrent()

        assertTrue(viewModel.searchResultState.value.isLoading)

        advanceUntilIdle()
        assertFalse(viewModel.searchResultState.value.isLoading)
    }

    @Test
    fun retry_afterFailure_retriesLatestQueryWithoutDebounce() = runTest(testDispatcher) {
        fakeRepository.exception = Exception("Network error")
        viewModel.onSearchTextChange("Aarav")
        advanceUntilIdle()
        assertTrue(viewModel.searchResultState.value.canRetry)

        fakeRepository.exception = null
        fakeRepository.students = StudentFixtures.students

        viewModel.retry()
        runCurrent()

        val state = viewModel.searchResultState.value
        assertEquals(listOf(StudentFixtures.students.first()), state.student)
        assertFalse(state.isLoading)
        assertFalse(state.canRetry)
        assertTrue(state.error.isEmpty())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
}
