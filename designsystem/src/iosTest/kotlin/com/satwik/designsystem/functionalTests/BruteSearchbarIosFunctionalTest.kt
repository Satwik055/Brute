package com.satwik.designsystem.functionalTests

class BruteSearchbarIosFunctionalTest : BruteSearchbarFunctionalScenarios() {
    override fun runUiTest(block: UiTestScope.() -> Unit) = runIosUiTest(block)
}
