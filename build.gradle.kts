// Top-level build file where you can add configuration options common to all sub-projects/modules.
buildscript {
    dependencies {
        // AGP 9 built-in Kotlin defaults to 2.2.10. Firebase AI on-device
        // ships Kotlin 2.4 metadata, so the compiler must be 2.4 or newer.
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21")
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false

    // Google services Gradle plugin, required to read app/google-services.json.
    id("com.google.gms.google-services") version "4.6.0" apply false
}