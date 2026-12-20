package com.ironclad.brute.feature.detail

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ironclad.brute.core.data.StudentRepository

class DetailViewModelFactory(private val repository: StudentRepository) :
    ViewModelProvider.Factory by viewModelFactory({
        initializer { DetailScreenViewModel(repository) }
    })
