package com.ironclad.brute.core.data.fixture

object JsonFixtureLoader {

    fun load(path: String): String = requireNotNull(
        javaClass.classLoader?.getResourceAsStream(path)
    ) {
        "Fixture not found: $path"
    }.bufferedReader().use { it.readText() }
}
