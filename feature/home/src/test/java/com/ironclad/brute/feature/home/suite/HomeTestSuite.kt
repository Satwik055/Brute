package com.ironclad.brute.feature.home.suite

import com.ironclad.brute.feature.home.integrationTests.HomeRouteIntegrationTest
import com.ironclad.brute.feature.home.integrationTests.HomeScreenScrollingTest
import com.ironclad.brute.feature.home.screenshotTests.HomeScreenScreenshotTest
import com.ironclad.brute.feature.home.unitTests.HomeViewModelTest
import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Suite::class)
@Suite.SuiteClasses(
    HomeViewModelTest::class,
    HomeRouteIntegrationTest::class,
    HomeScreenScrollingTest::class,
    HomeScreenScreenshotTest::class
)
class HomeTestSuite
