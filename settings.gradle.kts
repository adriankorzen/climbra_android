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
        // Robolectric's Android image (200 MB) from Google's mirror of Maven Central, which answers GitHub's shared
        // runners with 429 (Too Many Requests); without the file there Gradle goes on to Maven Central
        maven("https://maven-central.storage-download.googleapis.com/maven2") {
            name = "mavenCentralMirror"
            content { includeModule("org.robolectric", "android-all-instrumented") }
        }
        mavenCentral()
    }
}

rootProject.name = "climbra.app"
include(":app")
