plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "id.xypi"
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        applicationId = "id.xypi"
        minSdk = 26
        targetSdk = 36
        versionCode = 81
        versionName = "0.8.1"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    androidResources {
        generateLocaleConfig = true
        localeFilters += listOf("in", "en")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
        // Varian seperti rilis untuk Macrobenchmark: tanpa debuggable, ditandatangani debug agar bisa diinstall.
        // Harus dibuat SETELAH release dikonfigurasi: initWith menyalin nilai saat ini,
        // jadi benchmark ikut ter-minify. Kebalik urutan = benchmark tidak ter-minify (9,47 MB).
        create("benchmark") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.core:core-ktx:1.20.0")
    implementation("androidx.datastore:datastore-preferences:1.3.0")
    implementation("androidx.activity:activity-compose:1.13.1")
    implementation("androidx.profileinstaller:profileinstaller:1.4.1")
    testImplementation("junit:junit:4.13.2")
}
