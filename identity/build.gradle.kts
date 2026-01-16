plugins {
    id("com.android.library")
}

android {
    namespace = "com.p2p.framework.identity"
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
    // Standard library dependencies
}