package com.satwik.designsystem.functionalTests

class BruteButtonIosFunctionalTest : BruteButtonFunctionalScenarios() {
    override fun runUiTest(block: UiTestScope.() -> Unit) = runIosUiTest(block)
}
