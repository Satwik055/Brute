plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotiln.serializer.plugin)
}

kotlin {
    jvm()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.serialization.json)
        }
    }
}