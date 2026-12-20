plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.ironclad.brute.core.testing"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    api(project(":core:model"))
    api(project(":core:data"))
    api(project(":core:logging"))
    api(project(":core:analytics"))
    api(libs.kotlinx.coroutines.test)
}
