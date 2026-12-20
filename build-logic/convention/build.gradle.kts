import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    compileOnly("com.android.tools.build:gradle:${libs.versions.agp.get()}")
    compileOnly("org.jetbrains.kotlin:kotlin-gradle-plugin:${libs.versions.kotlin.get()}")
    compileOnly("dev.detekt:detekt-gradle-plugin:${libs.versions.detekt.get()}")
    compileOnly("org.jlleitschuh.gradle:ktlint-gradle:${libs.versions.ktlint.get()}")
}

gradlePlugin {
    plugins {
        register("jvmLibrary") {
            id = "brute.jvm.library"
            implementationClass = "JvmLibraryConventionPlugin"
        }
        register("androidLibrary") {
            id = "brute.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidFeature") {
            id = "brute.android.feature"
            implementationClass = "AndroidFeatureConventionPlugin"
        }
    }
}
