# TODO: Generate the complete contents of this file.

rootProject.name = "scheduler-service"

pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
    }
}

include(":shared:events")
include(":shared:idempotency")
include(":shared:logging")
include(":shared:validation")