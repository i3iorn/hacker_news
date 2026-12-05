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
            storeFile = file("../keystore/release.keystore")
            // Values are required only when the release keystore is present;
            // read here but validated below before signing is applied.
            storePassword = System.getenv("RELEASE_KEYSTORE_PASSWORD") ?: ""
            keyAlias = System.getenv("RELEASE_KEY_ALIAS") ?: ""
            keyPassword = System.getenv("RELEASE_KEY_PASSWORD") ?: ""
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            val keystore = file("../keystore/release.keystore")
            if (keystore.exists() && System.getenv("RELEASE_KEYSTORE_PASSWORD") != null) {
                val sp = System.getenv("RELEASE_KEYSTORE_PASSWORD")!!
                val ka = System.getenv("RELEASE_KEY_ALIAS")!!
                val kp = System.getenv("RELEASE_KEY_PASSWORD")!!
                signingConfig = signingConfigs.create("release") {
                    storeFile = keystore
                    storePassword = sp
                    keyAlias = ka
                    keyPassword = kp
                }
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
