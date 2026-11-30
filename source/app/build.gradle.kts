import com.android.build.gradle.internal.api.BaseVariantOutputImpl
import com.android.build.OutputFile

plugins {
    id("com.android.application")
    id("kotlin-android")
    id("org.jetbrains.kotlin.plugin.compose") version libs.versions.kotlin.get()
    id("com.squareup.sqldelight")
    kotlin("plugin.serialization") version "2.1.0"
}

repositories {
    mavenLocal()
    google()
    mavenCentral()
    gradlePluginPortal()
    maven(url = "https://jitpack.io")
}

android {
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    namespace = "com.ricklou.notes"

    defaultConfig {
        applicationId = "com.ricklou.notes"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()

        versionCode = libs.versions.notepad.versionCode.get().toInt()
        versionName = libs.versions.notepad.versionName.get()

        resourceConfigurations.addAll(
            listOf(
                "en", "fr", "ko", "nl", "pl", "zh-rCN", "zh-rSG", "it", "de", "ru", "cs",
                "pt-rBR", "no", "zh-rTW", "ar", "tr", "el", "bn", "sw", "es", "ja"
            )
        )

        vectorDrawables {
            useSupportLibrary = true
        }

        buildConfigField("long", "TIMESTAMP", "${System.currentTimeMillis()}L")
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("armeabi-v7a", "arm64-v8a", "x86_64")
            isUniversalApk = true
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        freeCompilerArgs = freeCompilerArgs + listOf(
            "-opt-in=kotlin.RequiresOptIn"
        )
    }

    signingConfigs {
        create("release") {
            // No keystore is distributed with this repository.
            // Provide your own keystore through the following environment variables.
            storeFile = System.getenv("KSTOREFILE")?.let { File(it) }
            storePassword = System.getenv("KSTOREPWD")
            keyAlias = System.getenv("KEYALIAS")
            keyPassword = System.getenv("KEYPWD")
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            manifestPlaceholders["appName"] = "@string/app_name_debug"
        }

        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles.add(getDefaultProguardFile("proguard-android-optimize.txt"))
            proguardFiles.add(file("proguard-rules.pro"))
            signingConfig = signingConfigs.getByName("release")
            manifestPlaceholders["appName"] = "@string/app_name"

            applicationVariants.all {
                outputs.map { it as BaseVariantOutputImpl }
                    .forEach { output ->
                        val abi = output.getFilter(OutputFile.ABI)
                        output.outputFileName = if (abi != null) {
                            "RickLouNotes-${defaultConfig.versionName}-${abi}.apk"
                        } else {
                            "RickLouNotes-${defaultConfig.versionName}-universal.apk"
                        }
                    }
            }
        }
    }

    lint {
        abortOnError = false
    }
}

dependencies {
    implementation(libs.bundles.androidx)
    implementation(libs.bundles.compose)
    implementation(libs.bundles.coroutines)
    implementation(libs.bundles.koin)
    implementation(libs.bundles.richtext)

    implementation(libs.composePreferences)
    implementation(libs.fsaf)
    implementation(libs.linkifyText)
    implementation(libs.okio)
    implementation(libs.sqldelight)
    implementation(libs.systemuicontroller)
    implementation(libs.kotlinjson)
    debugImplementation(libs.compose.ui.tooling)
    coreLibraryDesugaring(libs.android.coreLibraryDesugaring)
}
