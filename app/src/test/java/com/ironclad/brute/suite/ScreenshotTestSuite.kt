package com.ironclad.brute.suite

import com.ironclad.brute.features.home.HomeScreenScreenshotTest

import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Suite::class)
@Suite.SuiteClasses(
    HomeScreenScreenshotTest::class
)
class ScreenshotTestSuite