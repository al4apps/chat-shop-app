import org.jetbrains.kotlin.gradle.dsl.JvmTarget

val debugApiBaseUrl = providers.gradleProperty("OPERATOR_API_BASE_URL_DEBUG")
    .orElse(providers.environmentVariable("OPERATOR_API_BASE_URL_DEBUG"))
    .orElse(providers.gradleProperty("API_BASE_URL_DEBUG"))
    .orElse(providers.environmentVariable("API_BASE_URL_DEBUG"))
    .orElse("http://10.0.2.2:8080/api/v1")
val releaseApiBaseUrl = providers.gradleProperty("OPERATOR_API_BASE_URL_RELEASE")
    .orElse(providers.environmentVariable("OPERATOR_API_BASE_URL_RELEASE"))
    .orElse(providers.gradleProperty("API_BASE_URL_RELEASE"))
    .orElse(providers.environmentVariable("API_BASE_URL_RELEASE"))

val operatorKeystoreFile = providers.gradleProperty("OPERATOR_KEYSTORE_FILE")
    .orElse(providers.environmentVariable("OPERATOR_KEYSTORE_FILE"))
val operatorKeystorePassword = providers.gradleProperty("OPERATOR_KEYSTORE_PASSWORD")
    .orElse(providers.environmentVariable("OPERATOR_KEYSTORE_PASSWORD"))
val operatorKeyAlias = providers.gradleProperty("OPERATOR_KEY_ALIAS")
    .orElse(providers.environmentVariable("OPERATOR_KEY_ALIAS"))
val operatorKeyPassword = providers.gradleProperty("OPERATOR_KEY_PASSWORD")
    .orElse(providers.environmentVariable("OPERATOR_KEY_PASSWORD"))

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    implementation(project(":shared"))

    implementation(libs.androidx.activity.compose)
    implementation(libs.koin.android)

    implementation(libs.compose.runtime)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui)
    implementation(libs.compose.components.resources)
    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)
}

android {
    namespace = "com.al4apps.chatshop.operator"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.al4apps.chatshop.operator"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    signingConfigs {
        if (operatorKeystoreFile.isPresent) {
            create("operator") {
                storeFile = file(operatorKeystoreFile.get())
                storePassword = operatorKeystorePassword.orNull
                keyAlias = operatorKeyAlias.orNull
                keyPassword = operatorKeyPassword.orNull
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField(
                "String",
                "API_BASE_URL",
                "\"${debugApiBaseUrl.get()}\"",
            )
        }
        release {
            signingConfig = signingConfigs.findByName("operator")
            isMinifyEnabled = false
            buildConfigField(
                "String",
                "API_BASE_URL",
                "\"${releaseApiBaseUrl.orNull.orEmpty()}\"",
            )
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

if (gradle.startParameter.taskNames.any { it.contains("Release", ignoreCase = true) }) {
    val releaseUrl = releaseApiBaseUrl.orNull
    check(!releaseUrl.isNullOrBlank()) {
        "OPERATOR_API_BASE_URL_RELEASE (or API_BASE_URL_RELEASE) is required for release builds."
    }
    check(releaseUrl.startsWith("https://")) {
        "Operator release API URL must use https://"
    }
    check(!releaseUrl.contains("localhost", ignoreCase = true) && !releaseUrl.contains("10.0.2.2")) {
        "Operator release API URL must not point to a development host"
    }
}
