package com.satwik.suites

import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Suite::class)
@Suite.SuiteClasses(
    FunctionalTestSuite::class,
    ScreenshotTestSuite::class
)
class DesignSystemTestSuite