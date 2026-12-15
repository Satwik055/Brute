package com.satwik.suites

import com.satwik.designsystem.brute_button.screenshotTests.BruteButtonScreenshotTest
import com.satwik.designsystem.brute_list_item.screenshotTests.BruteListItemScreenshotTest
import com.satwik.designsystem.brute_search_view.screenshotTests.BruteSearchViewScreenshotTest
import com.satwik.designsystem.brute_searchbar.screenshotTests.BruteSearchbarScreenshotTest
import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Suite::class)
@Suite.SuiteClasses(
    BruteButtonScreenshotTest::class,
    BruteListItemScreenshotTest::class,
    BruteSearchViewScreenshotTest::class,
    BruteSearchbarScreenshotTest::class
)
class ScreenshotTestSuite