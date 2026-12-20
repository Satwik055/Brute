package com.ironclad.brute.feature.search.suite

import com.ironclad.brute.feature.search.integrationTests.SearchRouteIntegrationTest
import com.ironclad.brute.feature.search.integrationTests.SearchScreenScrollingTest
import com.ironclad.brute.feature.search.screenshotTests.SearchScreenScreenshotTest
import com.ironclad.brute.feature.search.unitTests.SearchScreenViewModelTest
import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Suite::class)
@Suite.SuiteClasses(
    SearchScreenViewModelTest::class,
    SearchRouteIntegrationTest::class,
    SearchScreenScrollingTest::class,
    SearchScreenScreenshotTest::class
)
class SearchTestSuite
