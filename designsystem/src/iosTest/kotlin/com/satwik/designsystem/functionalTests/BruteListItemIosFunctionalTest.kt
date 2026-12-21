package com.satwik.designsystem.functionalTests

class BruteListItemIosFunctionalTest : BruteListItemFunctionalScenarios() {
    override fun runUiTest(block: UiTestScope.() -> Unit) = runIosUiTest(block)
}
