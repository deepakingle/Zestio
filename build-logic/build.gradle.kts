plugins {
    `kotlin-dsl`
}

group = "com.zestio.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    // Hardcode plugin artifact versions to avoid version-catalog sharing issues
    // with composite builds in Gradle 8.x. Keep these in sync with gradle/libs.versions.toml.
    compileOnly("com.android.tools.build:gradle:8.4.1")
    compileOnly("org.jetbrains.kotlin:kotlin-gradle-plugin:2.0.0")
    compileOnly("org.jetbrains.kotlin:compose-compiler-gradle-plugin:2.0.0")
    compileOnly("com.google.dagger:hilt-android-gradle-plugin:2.51.1")
    compileOnly("com.google.devtools.ksp:com.google.devtools.ksp.gradle.plugin:2.0.0-1.0.21")
}

gradlePlugin {
    plugins {
        register("androidLibrary") {
            id = "zestio.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidFeature") {
            id = "zestio.android.feature"
            implementationClass = "AndroidFeatureConventionPlugin"
        }
        register("androidCompose") {
            id = "zestio.android.compose"
            implementationClass = "ComposeConventionPlugin"
        }
        register("androidHilt") {
            id = "zestio.android.hilt"
            implementationClass = "HiltConventionPlugin"
        }
    }
}
