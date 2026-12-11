plugins {
    id("com.android.application")
}

android {
    namespace = "dev.schrammel.hackernews"
    compileSdk = 37

    defaultConfig {
        applicationId = "dev.schrammel.hackernews"
        minSdk = 26
        targetSdk = 37
        versionCode = 12
        versionName = "1.0.10"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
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

    buildToolsVersion = "36.0.0"
}

dependencies {
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("org.json:json:20260814")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20260814")
}
