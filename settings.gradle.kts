// Maintained by the integrator - feature owners should not edit it.
pluginManagement {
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
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "DevStudentDashboard"

// The dashboard app (integration point).
include(":app")

// One module per feature, named <owner>-<feature>.
include(":surya-github-trends")
include(":reina-weather-conditions")
include(":putra-tech-news")
include(":candra-password-analyzer")
include(":andry-holiday-countdown")
include(":tristan-focus-time-analysis")
include(":salma-exchange-rate")
