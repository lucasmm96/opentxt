import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

/**
 * Release signing details, loaded from `keystore.properties` in the repository
 * root (git-ignored; see `keystore.properties.example`).
 *
 * Loaded defensively so that a fresh clone with no keystore can still build:
 * `assembleRelease` and `bundleRelease` then produce an *unsigned* artifact
 * instead of failing outright.
 */
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        FileInputStream(keystorePropertiesFile).use { load(it) }
    }
}

android {
    namespace = "com.opentxt.app"
    compileSdk = 37
    // Compose 1.13 requires compiling against API 37.1 or newer.
    compileSdkMinor = 2

    defaultConfig {
        // Stable public identity. Changing this after the first Play upload is
        // not possible — it would be a new app, with no users and no reviews.
        // `namespace` stays com.opentxt.app on purpose: it only names the R
        // class and the generated code, and renaming it would touch every file
        // for no user-visible benefit.
        applicationId = "io.github.lucasmm96.opentxt"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "0.2.0"
    }

    signingConfigs {
        if (keystorePropertiesFile.exists()) {
            create("release") {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = signingConfigs.findByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    bundle {
        language {
            // The app has its own language picker (see LanguageRepository), so it
            // cannot rely on Play delivering only the device's language split: a
            // user who switches to Spanish on a Portuguese phone would otherwise
            // fall back to English. Shipping all three locales costs a few KB.
            enableSplit = false
        }
    }

    lint {
        lintConfig = file("lint.xml")
        // Warnings should not silently accumulate, but they should not break
        // the build either — errors still do.
        abortOnError = true
        checkDependencies = false
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.datastore.preferences)

    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)

    debugImplementation(libs.androidx.ui.tooling)

    testImplementation(libs.junit)
}
