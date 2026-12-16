package com.ironclad.brute.features.detail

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

class DetailScreenViewModel(
    private val repository: StudentRepository = RetrofitStudentRepositoryImpl(),
    private val crashReporter: CrashReporter = FirebaseCrashReporter()
) : ViewModel() {

    private val _detailScreenState = mutableStateOf(DetailScreenState())
    val detailScreenState:State<DetailScreenState> = _detailScreenState

    private var lastStudentId: Int? = null

    fun retry() {
        val studentId = lastStudentId ?: return
        if (_detailScreenState.value.isLoading) return
        getStudentById(studentId)
    }

    fun getStudentById(id:Int){
        lastStudentId = id
        viewModelScope.launch {

            _detailScreenState.value = DetailScreenState(isLoading = true)
            try {
                crashReporter.setCustomKey("student_id", id.toString())
                crashReporter.log("Fetching student detail (id=$id)")
                val student = repository.getStudentById(id)
                _detailScreenState.value = DetailScreenState(student = student)
            }
            catch (e: CancellationException) {
                throw e
            }
            catch (e:Exception){
                crashReporter.recordException(e)
                _detailScreenState.value = DetailScreenState(error = e.toUserFriendlyMessage())
            }
        }
    }
}