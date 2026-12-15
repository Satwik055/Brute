package com.ironclad.brute.suite

import com.ironclad.brute.data.docs.integrationTest.StudentRepositoryIntegrationTest
import com.ironclad.brute.features.detail.integrationTests.DetailRouteIntegrationTest
import com.ironclad.brute.features.home.integrationTests.HomeRouteIntegrationTest
import com.ironclad.brute.features.home.integrationTests.HomeScreenNavigationTest
import com.ironclad.brute.features.home.integrationTests.HomeScreenScrollingTest
import com.ironclad.brute.features.search.integrationTests.SearchRouteIntegrationTest
import com.ironclad.brute.features.search.integrationTests.SearchScreenNavigationTest
import com.ironclad.brute.features.search.integrationTests.SearchScreenScrollingTest
import org.junit.runner.RunWith
import org.junit.runners.Suite

@RunWith(Suite::class)
@Suite.SuiteClasses(
    HomeRouteIntegrationTest::class,
    HomeScreenNavigationTest::class,
    HomeScreenScrollingTest::class,
    DetailRouteIntegrationTest::class,
    SearchRouteIntegrationTest::class,
    SearchScreenNavigationTest::class,
    SearchScreenScrollingTest::class,
    StudentRepositoryIntegrationTest::class
)
class IntegrationTestSuite
