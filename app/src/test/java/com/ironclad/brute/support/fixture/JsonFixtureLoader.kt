package com.ironclad.brute.support.fixture

object JsonFixtureLoader {

    fun load(path: String): String {
        return requireNotNull(
            javaClass.classLoader?.getResourceAsStream(path)
        ) {
            "Fixture not found: $path"
        }.bufferedReader().use { it.readText() }
    }
}