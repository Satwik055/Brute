package com.ironclad.brute.feature.home

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ironclad.brute.core.data.StudentRepository

class HomeViewModelFactory(private val repository: StudentRepository) :
    ViewModelProvider.Factory by viewModelFactory({
        initializer { HomeViewModel(repository) }
    })
