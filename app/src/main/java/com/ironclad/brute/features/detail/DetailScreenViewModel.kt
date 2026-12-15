package com.ironclad.brute.features.detail

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ironclad.brute.core.exceptions.StudentNotFound
import com.ironclad.brute.data.students.data.RetrofitStudentRepositoryImpl
import com.ironclad.brute.data.students.domain.repository.StudentRepository
import kotlinx.coroutines.launch

class DetailScreenViewModel(
    private val repository: StudentRepository = RetrofitStudentRepositoryImpl()
) : ViewModel() {

    private val _detailScreenState = mutableStateOf(DetailScreenState())
    val detailScreenState:State<DetailScreenState> = _detailScreenState

    fun getStudentById(id:Int){
        viewModelScope.launch {

            _detailScreenState.value = DetailScreenState(isLoading = true)
            try {
                val student = repository.getStudentById(id)
                _detailScreenState.value = DetailScreenState(student = student)
            }
            catch (e:Exception){
                _detailScreenState.value = DetailScreenState(error = e.message ?: "Failed to load student details")
            }
        }
    }
}