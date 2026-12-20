package com.ironclad.brute.feature.detail.suite

import com.ironclad.brute.feature.detail.integrationTests.DetailRouteIntegrationTest
import com.ironclad.brute.feature.detail.screenshotTests.DetailsScreenScreenshotTest
import com.ironclad.brute.feature.detail.unitTests.DetailScreenViewModelTest
import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Suite::class)
@Suite.SuiteClasses(
    DetailScreenViewModelTest::class,
    DetailRouteIntegrationTest::class,
    DetailsScreenScreenshotTest::class
)
class DetailTestSuite
