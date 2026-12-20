plugins {
    id("brute.android.library")
}

android {
    namespace = "com.ironclad.brute.core.testing"
}

dependencies {
    api(project(":core:model"))
    api(project(":core:data"))
    api(project(":core:logging"))
    api(project(":core:analytics"))
    api(libs.kotlinx.coroutines.test)
}
