package com.ironclad.brute.suite

import com.ironclad.brute.features.detail.functionalTests.DetailRouteIntegrationTest
import com.ironclad.brute.features.detail.functionalTests.DetailScreenViewModelTest
import com.ironclad.brute.features.home.functionalTests.HomeRouteIntegrationTest
import com.ironclad.brute.features.home.functionalTests.HomeScreenNavigationTest
import com.ironclad.brute.features.home.functionalTests.HomeScreenScrollingTest
import com.ironclad.brute.features.home.functionalTests.HomeViewModelTest
import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Suite::class)
@Suite.SuiteClasses(
    HomeRouteIntegrationTest::class,
    HomeScreenNavigationTest::class,
    HomeScreenScrollingTest::class,
    HomeViewModelTest::class,
    DetailRouteIntegrationTest::class,
    DetailScreenViewModelTest::class
)
class FunctionalTestSuite