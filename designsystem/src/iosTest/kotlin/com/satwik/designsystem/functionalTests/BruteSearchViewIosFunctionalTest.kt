package com.satwik.designsystem.functionalTests

class BruteSearchViewIosFunctionalTest : BruteSearchViewFunctionalScenarios() {
    override fun runUiTest(block: UiTestScope.() -> Unit) = runIosUiTest(block)
}
