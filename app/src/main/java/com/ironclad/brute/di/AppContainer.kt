package com.ironclad.brute.di

import com.ironclad.brute.core.data.RetrofitStudentRepositoryImpl
import com.ironclad.brute.core.data.StudentRepository
import com.ironclad.brute.core.network.StudentApiFactory

object AppContainer {
    private val studentApi = StudentApiFactory().create()
    val studentRepository: StudentRepository = RetrofitStudentRepositoryImpl(studentApi)
}
