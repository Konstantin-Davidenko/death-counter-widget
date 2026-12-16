plugins {
    id("com.android.application")
}

android {
    namespace = "lv.konst.deathcounter"
    compileSdk = 36
    buildToolsVersion = "36.0.0"

    defaultConfig {
        applicationId = "lv.konst.deathcounter"
        minSdk = 26
        targetSdk = 36
        versionCode = 3
        versionName = "1.2"
    }

    signingConfigs {
        getByName("debug") {
            // A keystore kept inside the project folder (not in git): every local build is signed
            // with the same key, so a newer APK always installs over the older one as an update.
            // Without the file the default debug key of the Android SDK is used.
            val keystore = rootProject.file("keystore/debug.keystore")
            if (keystore.exists()) {
                storeFile = keystore
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // Framework APIs only: no AndroidX, Compose, Material or Glance.
    testImplementation("junit:junit:4.13.2")
}
