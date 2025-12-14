import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

android {
    namespace = "com.superkent.familydrugcabinet"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.superkent.familydrugcabinet"
        minSdk = 24
        targetSdk = 36
        versionCode = 2
        versionName = "1.2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        ndk {
            debugSymbolLevel = "FULL"
        }
    }
    
    // Load local.properties for Ad IDs
    val localPropertiesFile = rootProject.file("local.properties")
    val localProperties = Properties()
    if (localPropertiesFile.exists()) {
        localProperties.load(localPropertiesFile.inputStream())
    }

    // Signing config for release builds (uses local.properties - gitignored)
    signingConfigs {
        create("release") {
            val keystorePath = localProperties.getProperty("KEYSTORE_FILE") ?: ""
            val keystorePass = localProperties.getProperty("KEYSTORE_PASSWORD") ?: ""
            val keyAliasName = localProperties.getProperty("KEY_ALIAS") ?: ""
            val keyPass = localProperties.getProperty("KEY_PASSWORD") ?: ""
            
            if (keystorePath.isNotBlank() && File(keystorePath).exists()) {
                storeFile = File(keystorePath)
                storePassword = keystorePass
                keyAlias = keyAliasName
                keyPassword = keyPass
            }
        }
    }

    buildTypes {
        // AdMob Test IDs (for debug builds)
        val testBannerId = "ca-app-pub-3940256099942544/6300978111"
        val testInterstitialId = "ca-app-pub-3940256099942544/1033173712"
        val testNativeId = "ca-app-pub-3940256099942544/2247696110"
        val testAppOpenId = "ca-app-pub-3940256099942544/9257395921"
        
        // Production IDs from local.properties (optional)
        val prodBannerId = localProperties.getProperty("AD_UNIT_BANNER") ?: ""
        val prodInterstitialId = localProperties.getProperty("AD_UNIT_INTERSTITIAL") ?: ""
        val prodNativeId = localProperties.getProperty("AD_UNIT_NATIVE") ?: ""
        val prodAppOpenId = localProperties.getProperty("AD_UNIT_APP_OPEN") ?: ""
        
        debug {
            // DEBUG: Use Test IDs
            buildConfigField("String", "AD_UNIT_BANNER", "\"$testBannerId\"")
            buildConfigField("String", "AD_UNIT_INTERSTITIAL", "\"$testInterstitialId\"")
            buildConfigField("String", "AD_UNIT_NATIVE", "\"$testNativeId\"")
            buildConfigField("String", "AD_UNIT_APP_OPEN", "\"$testAppOpenId\"")
            buildConfigField("Boolean", "IS_TEST_ADS", "true")
        }
        
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            
            // Use release signing config if available
            signingConfig = signingConfigs.getByName("release")
            
            // RELEASE: Use Production IDs or fallback to test
            buildConfigField("String", "AD_UNIT_BANNER", "\"${prodBannerId.ifBlank { testBannerId }}\"")
            buildConfigField("String", "AD_UNIT_INTERSTITIAL", "\"${prodInterstitialId.ifBlank { testInterstitialId }}\"")
            buildConfigField("String", "AD_UNIT_NATIVE", "\"${prodNativeId.ifBlank { testNativeId }}\"")
            buildConfigField("String", "AD_UNIT_APP_OPEN", "\"${prodAppOpenId.ifBlank { testAppOpenId }}\"")
            buildConfigField("Boolean", "IS_TEST_ADS", "${prodBannerId.isBlank()}")
        }
    }
    
    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    
    tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
            freeCompilerArgs.addAll(
                "-opt-in=kotlin.RequiresOptIn",
                "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
                "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi",
                "-opt-in=androidx.compose.animation.ExperimentalAnimationApi",
            )
        }
    }
    


    lint {
        textReport = true
        abortOnError = false
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(project(":shared"))
    // AndroidX Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation("androidx.appcompat:appcompat:1.7.1")
    
    // Jetpack Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    
    // Navigation Compose
    implementation(libs.androidx.navigation.compose)
    
    // DataStore Preferences
    implementation("androidx.datastore:datastore-preferences:1.2.0")
    
    // Google Mobile Ads (AdMob)
    implementation("com.google.android.gms:play-services-ads:24.9.0")
    
    // Google Play Billing
    implementation("com.android.billingclient:billing-ktx:8.2.0")
    
    // Room Database
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    
    // WorkManager
    implementation(libs.androidx.work.runtime.ktx)
    
    // CameraX
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    
    // ML Kit
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.datetime)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.mlkit.barcode.scanning)
    implementation(libs.mlkit.text.recognition)
    
    // Guava for CameraX ListenableFuture
    implementation("androidx.concurrent:concurrent-futures-ktx:1.3.0")
    implementation("com.google.guava:guava:33.5.0-android")
    
    // Gson for JSON parsing
    implementation("com.google.code.gson:gson:2.13.2")
    
    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    
    // Java 8+ API desugaring (for java.time on API < 26)
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
}

// Room schema configuration (Room plugin 2.7.0+)
room {
    schemaDirectory("$projectDir/schemas")
}

// KSP configuration
ksp {
    arg("room.incremental", "true")
}
