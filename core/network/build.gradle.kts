plugins {
    id("brute.jvm.library")
    alias(libs.plugins.kotiln.serializer.plugin)
}

dependencies {
    implementation(project(":core:model"))

    implementation(libs.retrofit.core)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
}
