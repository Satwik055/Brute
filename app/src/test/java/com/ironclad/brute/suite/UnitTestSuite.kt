package com.ironclad.brute.suite

import com.ironclad.brute.core.errors.unitTests.ErrorMapperTest
import com.ironclad.brute.features.detail.unitTests.DetailScreenViewModelTest
import com.ironclad.brute.features.home.unitTests.HomeViewModelTest
import com.ironclad.brute.features.search.unitTests.SearchScreenViewModelTest
import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Suite::class)
@Suite.SuiteClasses(
    ErrorMapperTest::class,
    HomeViewModelTest::class,
    DetailScreenViewModelTest::class,
    SearchScreenViewModelTest::class
)
class UnitTestSuite
