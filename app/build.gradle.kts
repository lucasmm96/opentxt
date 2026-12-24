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
        versionCode = 3
        versionName = "0.3.0"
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

            // Google's published sample IDs for the App Open and Banner
            // formats. They always serve test creatives, so debug builds never
            // touch the real AdMob account, whether or not it has ad units
            // configured yet.
            manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
            buildConfigField("String", "APP_OPEN_AD_UNIT_ID", "\"ca-app-pub-3940256099942544/9257395921\"")
            buildConfigField("String", "BANNER_AD_UNIT_ID", "\"ca-app-pub-3940256099942544/9214589741\"")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = signingConfigs.findByName("release")

            // Real AdMob identifiers. Not secrets like the keystore — they only
            // identify where ad requests are billed — so they live here rather
            // than in a git-ignored properties file.
            manifestPlaceholders["admobAppId"] = "ca-app-pub-REPLACE_WITH_REAL_APP_ID~0000000000"
            buildConfigField("String", "APP_OPEN_AD_UNIT_ID", "\"ca-app-pub-REPLACE_WITH_REAL_AD_UNIT_ID/0000000000\"")
            buildConfigField("String", "BANNER_AD_UNIT_ID", "\"ca-app-pub-REPLACE_WITH_REAL_AD_UNIT_ID/0000000000\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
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
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.play.services.ads)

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
