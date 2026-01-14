pluginManagement {
    repositories {
        google() // Move this to the top
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google() // Move this to the top
        mavenCentral()
    }
}

rootProject.name = "WiFiDirectManager"
include(":app")
include(":library")