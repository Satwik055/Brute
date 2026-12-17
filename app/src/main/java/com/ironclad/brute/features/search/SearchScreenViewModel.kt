package com.ironclad.brute.features.search

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ironclad.brute.core.errors.toUserFriendlyMessage
import com.ironclad.brute.core.exceptions.NoResultFound
import com.ironclad.brute.core.logging.CrashReporter
import com.ironclad.brute.core.logging.FirebaseCrashReporter
import com.ironclad.brute.data.students.data.RetrofitStudentRepositoryImpl
import com.ironclad.brute.data.students.domain.repository.StudentRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

class SearchScreenViewModel(
    private val repository: StudentRepository = RetrofitStudentRepositoryImpl(),
    private val crashReporter: CrashReporter = FirebaseCrashReporter()
) : ViewModel() {

    private companion object {
        const val SEARCH_DEBOUNCE_MILLIS = 500L
    }

    private val _searchResultState = mutableStateOf(SearchResultState())
    val searchResultState = _searchResultState

    private val _searchText = MutableStateFlow("")
    val searchText = _searchText.asStateFlow()

    private var completedSearchCounter = 0L
    private var searchJob: Job? = null

    init {
        observeSearchText()
    }

    fun onSearchTextChange(text: String) {
        _searchText.value = text
    }

    fun retry() {
        val query = _searchText.value
        if (query.isBlank() || _searchResultState.value.isLoading) return
        launchSearch(query)
    }

    @OptIn(FlowPreview::class)
    private fun observeSearchText() {
        viewModelScope.launch {
            _searchText
                .debounce(SEARCH_DEBOUNCE_MILLIS)
                .collectLatest { input ->
                    if (input.isBlank()) {
                        searchJob?.cancel()
                        _searchResultState.value = SearchResultState()
                        return@collectLatest
                    }
                    launchSearch(input)
                }
        }
    }

    private fun launchSearch(input: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _searchResultState.value = SearchResultState(isLoading = true)
            try {
                crashReporter.setCustomKey("search_query_length", input.length.toString())
                crashReporter.log("Searching students (queryLength=${input.length})")
                val student = repository.searchStudentByName(input)
                if (input != _searchText.value) {
                    return@launch
                }
                if (student.isEmpty()) {
                    throw NoResultFound()
                }
                crashReporter.setCustomKey("search_result_count", student.size.toString())
                completedSearchCounter += 1L
                _searchResultState.value = SearchResultState(
                    student = student,
                    completedSearchId = completedSearchCounter
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: NoResultFound) {
                if (input != _searchText.value) {
                    return@launch
                }
                crashReporter.setCustomKey("search_result_count", "0")
                crashReporter.log("Search returned no results (queryLength=${input.length})")
                completedSearchCounter += 1L
                _searchResultState.value = SearchResultState(
                    error = e.message.toString(),
                    canRetry = false,
                    completedSearchId = completedSearchCounter
                )
            } catch (e: Exception) {
                if (input != _searchText.value) {
                    return@launch
                }
                crashReporter.recordException(e)
                _searchResultState.value = SearchResultState(
                    error = e.toUserFriendlyMessage(),
                    canRetry = true
                )
            }
        }
    }
}
