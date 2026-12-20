package com.ironclad.brute.feature.search

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ironclad.brute.core.data.StudentRepository

class SearchViewModelFactory(private val repository: StudentRepository) :
    ViewModelProvider.Factory by viewModelFactory({
        initializer { SearchScreenViewModel(repository) }
    })
