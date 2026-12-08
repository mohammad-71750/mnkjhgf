plugins {
    id("com.android.application")
}

val tapsellVersion = "1.4.0-alpha05"
fun prop(name: String, default: String = "") =
    (project.findProperty(name) as String?)?.takeIf { it.isNotBlank() } ?: default

android {
    namespace = "ir.kalamehbaz.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "ir.mohammad.jadvalbaz"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        manifestPlaceholders["TapsellMediationAppKey"] = prop("TAPSELL_APP_KEY")
        manifestPlaceholders["TapsellMediationAppMarket"] = prop("TAPSELL_MARKET", "CafeBazaar")
        buildConfigField("String", "TAPSELL_REWARDED_ZONE", "\"${prop("TAPSELL_REWARDED_ZONE")}\"")
    }

    buildFeatures { buildConfig = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    signingConfigs {
        create("release") {
            storeFile = file("../jadval-release.jks")
            storePassword = prop("STORE_PASSWORD", "123456")
            keyAlias = "jadval-release"
            keyPassword = prop("KEY_PASSWORD", "123456")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }
}

dependencies {
    implementation("androidx.webkit:webkit:1.12.1")
    implementation("androidx.core:core:1.15.0")
    implementation("ir.tapsell:tapsell:$tapsellVersion")
    implementation("ir.tapsell.mediation.adapter:legacy:$tapsellVersion")
}
