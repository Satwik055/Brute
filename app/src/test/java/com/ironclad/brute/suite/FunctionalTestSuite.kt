package com.ironclad.brute.suite

import com.ironclad.brute.data.StudentRepositoryIntegrationTest
import com.ironclad.brute.features.detail.functionalTests.DetailRouteIntegrationTest
import com.ironclad.brute.features.detail.functionalTests.DetailScreenViewModelTest
import com.ironclad.brute.features.home.functionalTests.HomeRouteIntegrationTest
import com.ironclad.brute.features.home.functionalTests.HomeScreenNavigationTest
import com.ironclad.brute.features.home.functionalTests.HomeScreenScrollingTest
import com.ironclad.brute.features.home.functionalTests.HomeViewModelTest
import com.ironclad.brute.features.search.functionalTests.SearchRouteIntegrationTest
import com.ironclad.brute.features.search.functionalTests.SearchScreenNavigationTest
import com.ironclad.brute.features.search.functionalTests.SearchScreenScrollingTest
import com.ironclad.brute.features.search.functionalTests.SearchScreenViewModelTest
import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Suite::class)
@Suite.SuiteClasses(
    HomeRouteIntegrationTest::class,
    HomeScreenNavigationTest::class,
    HomeScreenScrollingTest::class,
    HomeViewModelTest::class,
    DetailRouteIntegrationTest::class,
    DetailScreenViewModelTest::class,
    SearchRouteIntegrationTest::class,
    SearchScreenNavigationTest::class,
    SearchScreenScrollingTest::class,
    SearchScreenViewModelTest::class,
    StudentRepositoryIntegrationTest::class
)
class FunctionalTestSuite