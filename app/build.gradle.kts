plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    // ✨ Plugin compose wajib sejak Kotlin 2.0
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21"
}

android {
    namespace = "id.antasari.lunaris"
    compileSdk = 34

    defaultConfig {
        applicationId = "id.antasari.lunaris"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.3"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // 🌈 Compose BOM untuk sinkronisasi versi
    val composeBom = platform("androidx.compose:compose-bom:2024.10.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    // 🧱 Komponen dasar Compose
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")

    // 🎨 Material 3
    implementation("androidx.compose.material3:material3")

    // 🧭 Navigasi Compose
    implementation("androidx.navigation:navigation-compose:2.8.3")

    // 💾 DataStore / Preferences
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // ⚙️ Lifecycle + ViewModel (buat rememberSaveable dll.)
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")

    // 👀 Debug tools
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
