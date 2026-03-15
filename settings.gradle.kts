pluginManagement {
    repositories {
        google()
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

rootProject.name = "CleanArch"

include(":app")
include(":domain")
include(":core:database")
include(":core:network")
include(":core:notifications")
include(":core:ui")
include(":feature:notes")
include(":feature:note-detail")
