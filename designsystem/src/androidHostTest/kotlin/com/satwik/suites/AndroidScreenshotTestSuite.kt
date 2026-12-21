package com.satwik.suites

import com.satwik.designsystem.screenshotTests.BruteButtonScreenshotTest
import com.satwik.designsystem.screenshotTests.BruteListItemScreenshotTest
import com.satwik.designsystem.screenshotTests.BruteSearchViewScreenshotTest
import com.satwik.designsystem.screenshotTests.BruteSearchbarScreenshotTest
import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Suite::class)
@Suite.SuiteClasses(
    BruteButtonScreenshotTest::class,
    BruteListItemScreenshotTest::class,
    BruteSearchViewScreenshotTest::class,
    BruteSearchbarScreenshotTest::class
)
class AndroidScreenshotTestSuite
