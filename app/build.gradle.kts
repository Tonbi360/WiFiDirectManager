plugins {
    id("com.android.application")
}

android {
    namespace = "com.p2p.framework.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.p2p.framework.app"
        minSdk = 21
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":library"))
    implementation(project(":handshake-qr")) 
    implementation(project(":identity"))// Add this
}