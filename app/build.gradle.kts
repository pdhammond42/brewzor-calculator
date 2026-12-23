plugins {
    id("com.android.application")
}

android {
    namespace = "com.brewzor.calculator"
    compileSdk = 36

    defaultConfig {
        // Provisional. It must be final before the first release, as changing it makes a new app.
        applicationId = "io.github.pdhammond42.brewzor"
        minSdk = 23
        targetSdk = 36
        versionCode = 11
        versionName = "2.0.0-dev"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        // The Danish and Spanish translations are partial. Missing text is shown in English.
        warning += "MissingTranslation"
    }

    // Google's encrypted dependency list, which F-Droid does not accept.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
