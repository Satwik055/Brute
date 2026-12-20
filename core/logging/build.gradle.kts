plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    id("org.jetbrains.kotlin.native.cocoapods")

}

kotlin {
    android {
        namespace = "com.ironclad.brute.core.logging"
        compileSdk = 37
        minSdk = 24
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
        }
    }

    iosArm64()
    iosSimulatorArm64()

    cocoapods {
        version = "1.0.0"
        summary = "Brute logging module"
        homepage = "https://github.com"

        ios.deploymentTarget = "15.0"

        pod("FirebaseCrashlytics")
    }

    sourceSets {
        commonMain.dependencies {
        }

        androidMain.dependencies {
            implementation(project.dependencies.platform(libs.firebase.bom))
            implementation(libs.firebase.crashlytics)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}