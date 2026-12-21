package com.satwik.suites

import com.satwik.designsystem.functionalTests.BruteButtonFunctionalTest
import com.satwik.designsystem.functionalTests.BruteListItemFunctionalTest
import com.satwik.designsystem.functionalTests.BruteSearchViewFunctionalTest
import com.satwik.designsystem.functionalTests.BruteSearchbarFunctionalTest
import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Suite::class)
@Suite.SuiteClasses(
    BruteButtonFunctionalTest::class,
    BruteListItemFunctionalTest::class,
    BruteSearchViewFunctionalTest::class,
    BruteSearchbarFunctionalTest::class,
)
class AndroidFunctionalTestSuite
