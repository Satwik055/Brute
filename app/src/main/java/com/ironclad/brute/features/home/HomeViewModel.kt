package com.ironclad.brute.features.home

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ironclad.brute.core.errors.toUserFriendlyMessage
import com.ironclad.brute.core.logging.CrashReporter
import com.ironclad.brute.core.logging.FirebaseCrashReporter
import com.ironclad.brute.data.students.data.RetrofitStudentRepositoryImpl
import com.ironclad.brute.data.students.domain.repository.StudentRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class HomeViewModel(
    private val studentRepository: StudentRepository = RetrofitStudentRepositoryImpl(),
    private val crashReporter: CrashReporter = FirebaseCrashReporter()
) : ViewModel() {

    private val _allStudentState = mutableStateOf(AllStudentState())
    val allStudentState: State<AllStudentState> = _allStudentState

    init {
        getAllStudents()
    }

    fun retry() {
        if (_allStudentState.value.isLoading) return
        getAllStudents()
    }

    private fun getAllStudents() {
        viewModelScope.launch {
            _allStudentState.value = AllStudentState(isLoading = true)
            try {
                crashReporter.log("Fetching all students")
                val allStudent = studentRepository.getAllStudent()
                crashReporter.setCustomKey("home_student_count", allStudent.size.toString())
                _allStudentState.value =
                    _allStudentState.value.copy(student = allStudent, isLoading = false)
            } catch (
                e: CancellationException
            ) {
                throw e
            } catch (e: Exception) {
                crashReporter.recordException(e)
                _allStudentState.value =
                    AllStudentState(error = e.toUserFriendlyMessage(), isLoading = false)
            }
        }
    }
}
