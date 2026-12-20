package com.satwik.macrobenchmark

import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScrollBenchmark {

    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun scrollHomeList() = benchmarkRule.measureRepeated(
        packageName = "com.ironclad.brute",
        metrics = listOf(FrameTimingMetric()),
        iterations = 5,
        setupBlock = {
            killProcess()
            pressHome()
            startActivityAndWait()
            check(device.wait(Until.hasObject(By.res("home_student_list")), 10_000)) {
                "Home student list did not appear"
            }
        }
    ) {
        val list = device.findObject(By.res("home_student_list"))
        list.setGestureMargin(device.displayWidth / 5)
        list.fling(Direction.DOWN)
    }
}