plugins {
    id("com.android.application")
}

android {
    namespace = "dev.schrammel.hackernews"
    compileSdk = 36

    defaultConfig {
        applicationId = "dev.schrammel.hackernews"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }

    signingConfigs {
        create("release") {
            // All values must be provided via CI environment (GitHub secrets).
            // No hardcoded defaults — builds fail fast if env vars are absent.
            storeFile = file("../keystore/release.keystore")
            storePassword = System.getenv("RELEASE_KEYSTORE_PASSWORD")!!
            keyAlias = System.getenv("RELEASE_KEY_ALIAS")!!
            keyPassword = System.getenv("RELEASE_KEY_PASSWORD")!!
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (file("../keystore/release.keystore").exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

dependencies {
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    testImplementation("org.json:json:20240303")
}
