import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

// Read API keys from local.properties (never committed).
// Add RAZORPAY_KEY_ID, WHATSAPP_PHONE_NUMBER_ID, WHATSAPP_ACCESS_TOKEN there.
val localProps = Properties().also { props ->
    val f = rootProject.file("local.properties")
    if (f.exists()) props.load(f.inputStream())
}

android {
    namespace = "com.zestio.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.zestio.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        buildConfigField("String", "BASE_URL", "\"https://api.zestio.com/v1/\"")
        buildConfigField(
            "String", "RAZORPAY_KEY_ID",
            "\"${localProps.getProperty("RAZORPAY_KEY_ID", "rzp_test_placeholder")}\""
        )
        buildConfigField(
            "String", "WHATSAPP_PHONE_NUMBER_ID",
            "\"${localProps.getProperty("WHATSAPP_PHONE_NUMBER_ID", "")}\""
        )
        buildConfigField(
            "String", "WHATSAPP_ACCESS_TOKEN",
            "\"${localProps.getProperty("WHATSAPP_ACCESS_TOKEN", "")}\""
        )
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            buildConfigField("String", "BASE_URL", "\"https://api.zestio.com/v1/\"")
        }
        debug {
            isMinifyEnabled = false
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            buildConfigField("String", "BASE_URL", "\"https://api-dev.zestio.com/v1/\"")
        }
        // AGP 8.x stamps the "debug" type with android:testOnly=true, which causes
        // Health Connect to refuse to list or grant permissions to the app.
        // "staging" is debuggable but does NOT get testOnly=true — use this variant
        // whenever you need to test Health Connect locally.
        create("staging") {
            isDebuggable = true
            isMinifyEnabled = false
            applicationIdSuffix = ".staging"
            versionNameSuffix = "-staging"
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("debug")
            buildConfigField("String", "BASE_URL", "\"https://api-dev.zestio.com/v1/\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(project(":core:core-ui"))
    implementation(project(":core:core-domain"))
    implementation(project(":core:core-data"))
    implementation(project(":core:core-auth"))
    implementation(project(":feature:feature-auth"))
    implementation(project(":feature:feature-trainee"))
    implementation(project(":feature:feature-owner"))
    implementation(project(":feature:feature-trainer"))
    implementation(project(":feature:feature-dietitian"))
    // Phase 4 core modules
    implementation(project(":core:core-health"))
    implementation(project(":core:core-payment"))
    implementation(project(":core:core-notifications"))
    // WorkManager + Hilt Work
    implementation(libs.androidx.work.runtime.ktx)
    implementation("androidx.hilt:hilt-work:1.2.0")
    ksp("androidx.hilt:hilt-compiler:1.2.0")

    // AndroidX
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.splashscreen)

    // Lifecycle
    implementation(libs.bundles.lifecycle)

    // Compose
    implementation(platform(libs.compose.bom))
    implementation(libs.bundles.compose)

    // Navigation
    implementation(libs.navigation.compose)

    // Hilt
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    ksp(libs.hilt.android.compiler)

    // Coroutines
    implementation(libs.bundles.coroutines)

    // Test
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)
}
