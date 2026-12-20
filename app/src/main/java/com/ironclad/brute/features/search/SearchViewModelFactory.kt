package com.ironclad.brute.features.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ironclad.brute.core.data.StudentRepository

class SearchViewModelFactory(private val repository: StudentRepository): ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SearchScreenViewModel(repository) as T
    }
}