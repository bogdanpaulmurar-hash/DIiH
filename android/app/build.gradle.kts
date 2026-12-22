// Aplicația Android DIiH: WebView cu pagina live + notificări, widgeturi, setări native.
// Versiunea nativă (versionName) se schimbă doar când se schimbă partea Android;
// pagina (index.html) se actualizează singură, fără APK nou.
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val apkVersionName = "1.0.2"
val apkVersionCode = 3

android {
    namespace = "ro.diih.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "ro.diih.app"
        minSdk = 26
        targetSdk = 35
        versionCode = apkVersionCode
        versionName = apkVersionName
    }

    // Cheia de semnare NU stă în repo: vine din secretele GitHub (variabile de mediu în build).
    val ksPath = System.getenv("DIIH_KEYSTORE_PATH")
    signingConfigs {
        if (ksPath != null) {
            create("release") {
                storeFile = file(ksPath)
                storePassword = System.getenv("DIIH_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("DIIH_KEY_ALIAS")
                keyPassword = System.getenv("DIIH_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (ksPath != null) signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { buildConfig = true }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.webkit:webkit:1.12.1")
    implementation("androidx.core:core-remoteviews:1.1.0")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}
