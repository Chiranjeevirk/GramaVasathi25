pluginManagement {
    repositories {
        google()              // ✅ REQUIRED
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()              // ✅ REQUIRED (THIS FIXES YOUR ERROR)
        mavenCentral()
    }
}

rootProject.name = "GramaVasathi"
include(":app")