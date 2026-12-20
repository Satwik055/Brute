plugins {
    id("brute.jvm.library")
    alias(libs.plugins.kotiln.serializer.plugin)
}

dependencies {
    implementation(libs.kotlinx.serialization.json)
}
