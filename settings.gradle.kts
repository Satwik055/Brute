pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Brute"
include(":app")
include(":designsystem")
include(":macrobenchmark")
include(":baselineprofile")
project(":baselineprofile").projectDir = file("baselineProfile")
include(":core:model")
include(":core:network")
include(":core:data")
include(":core:analytics")
include(":core:logging")
include(":core:testing")
include(":feature:home")
include(":feature:detail")
include(":feature:search")
