package com.satwik.designsystem

import android.app.Application
import android.content.ComponentName
import androidx.activity.ComponentActivity
import androidx.test.core.app.ApplicationProvider
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.robolectric.Shadows

/** Sets a NoActionBar theme on [ComponentActivity] for Robolectric screenshot tests without polluting the library manifest. */
class NoActionBarThemeRule : TestWatcher() {
    override fun starting(description: Description) {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val component = ComponentName(app, ComponentActivity::class.java)
        val info = app.packageManager.getActivityInfo(component, 0)
        info.theme = android.R.style.Theme_Material_Light_NoActionBar
        Shadows.shadowOf(app.packageManager).addOrUpdateActivity(info)
    }
}
