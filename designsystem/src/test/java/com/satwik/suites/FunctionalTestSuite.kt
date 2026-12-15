package com.satwik.suites

import com.satwik.designsystem.brute_button.functionalTests.BruteButtonFunctionalTest
import com.satwik.designsystem.brute_list_item.functionalTests.BruteListItemFunctionalTest
import com.satwik.designsystem.brute_search_view.functionalTests.BruteSearchViewFunctionalTest
import com.satwik.designsystem.brute_searchbar.functionalTests.BruteSearchbarFunctionalTest
import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Suite::class)
@Suite.SuiteClasses(
    BruteButtonFunctionalTest::class,
    BruteListItemFunctionalTest::class,
    BruteSearchViewFunctionalTest::class,
    BruteSearchbarFunctionalTest::class
)
class FunctionalTestSuite
