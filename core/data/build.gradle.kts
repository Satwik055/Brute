plugins {
    id("brute.jvm.library")
}

dependencies {
    implementation(project(":core:network"))
    implementation(project(":core:model"))

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.retrofit.core)
}
