package com.ironclad.brute.suite

import com.ironclad.brute.e2e.HomeScreenE2ETest
import com.ironclad.brute.e2e.SearchScreenE2ETest
import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Suite::class)
@Suite.SuiteClasses(
    HomeScreenE2ETest::class,
    SearchScreenE2ETest::class
)
class E2ETestSuite
