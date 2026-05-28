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
        // Razorpay Checkout SDK
        maven { url = uri("https://jitpack.io") }
    }
    // gradle/libs.versions.toml is auto-detected by Gradle 8+ as the "libs" catalog.
    // Explicitly calling create("libs") { from(...) } here would cause a duplicate error.
}

rootProject.name = "Zestio"

include(":app")
include(":core:core-ui")
include(":core:core-domain")
include(":core:core-data")
include(":core:core-auth")
include(":core:core-health")
include(":core:core-payment")
include(":core:core-notifications")
include(":feature:feature-auth")
include(":feature:feature-trainee")
include(":feature:feature-owner")
include(":feature:feature-trainer")
include(":feature:feature-dietitian")
