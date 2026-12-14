package com.satwik.suites

import com.satwik.designsystem.brute_button.BruteButtonFunctionalTest
import com.satwik.designsystem.brute_list_item.BruteListItemFunctionalTest
import com.satwik.designsystem.brute_search_view.BruteSearchViewFunctionalTest
import com.satwik.designsystem.brute_searchbar.BruteSearchbarFunctionalTest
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
