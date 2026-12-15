package com.ironclad.brute.suite

import com.ironclad.brute.features.detail.screenshotTests.DetailsScreenScreenshotTest
import com.ironclad.brute.features.home.screenshotTests.HomeScreenScreenshotTest
import com.ironclad.brute.features.search.screenshotTests.SearchScreenScreenshotTest

import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Suite::class)
@Suite.SuiteClasses(
    HomeScreenScreenshotTest::class,
    DetailsScreenScreenshotTest::class,
    SearchScreenScreenshotTest::class,
)
class ScreenshotTestSuite