package com.ironclad.brute.suite

import com.ironclad.brute.resilience.NetworkResilienceTest
import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Suite::class)
@Suite.SuiteClasses(
    NetworkResilienceTest::class
)
class NetworkResilienceTestSuite
