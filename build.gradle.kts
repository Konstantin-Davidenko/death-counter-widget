// Versions checked on 2026-12-16:
//   Android Gradle Plugin 9.5.3 (latest stable) needs Gradle 9.6.0+, JDK 17+, SDK Build Tools 36.0.0.
//   AGP 9.x compiles Kotlin itself ("built-in Kotlin"), so no kotlin-android plugin is applied.
//   It bundles Kotlin 2.2.10; the classpath entry below raises that to the latest stable Kotlin.
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.5.0")
    }
}

plugins {
    id("com.android.application") version "9.5.3" apply false
}
