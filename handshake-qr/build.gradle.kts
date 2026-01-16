plugins {
    id("com.android.library")
}

android {
    namespace = "com.p2p.framework.handshake"
    compileSdk = 34

    defaultConfig {
        minSdk = 21
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // Pure logic module - no external dependencies required yet.
}