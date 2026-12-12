import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Signing key lives outside the repository. Point PURRMODE_SIGNING at a properties file
// with storeFile, storePassword, keyAlias and keyPassword; otherwise the debug key is used.
val signingPath: String? = providers.gradleProperty("PURRMODE_SIGNING").orNull
    ?: System.getenv("PURRMODE_SIGNING")
val signing = signingPath?.let { path ->
    Properties().apply { file(path).inputStream().use { load(it) } }
}

android {
    namespace = "com.babycatbe.purrmode"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "com.babycatbe.purrmode"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0-diag"
    }

    signingConfigs {
        if (signing != null) {
            create("owner") {
                storeFile = file(signing.getProperty("storeFile"))
                storePassword = signing.getProperty("storePassword")
                keyAlias = signing.getProperty("keyAlias")
                keyPassword = signing.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        val owner = signingConfigs.findByName("owner")
        debug { if (owner != null) signingConfig = owner }
        release {
            if (owner != null) signingConfig = owner
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.media3:media3-exoplayer:1.11.1")
    implementation("androidx.media3:media3-session:1.11.1")
    testImplementation("junit:junit:4.13.2")
}
