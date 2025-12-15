plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.multiplatform)
    kotlin("plugin.serialization") version "2.2.21"
    // CocoaPods plugin - enable on Mac when running pod install
    // id("org.jetbrains.kotlin.native.cocoapods") version "2.2.21"
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
    
    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
        }
    }
    
    // iOS targets
    iosX64()
    iosArm64()
    iosSimulatorArm64()
    
    // CocoaPods configuration - uncomment on Mac
    /*
    cocoapods {
        summary = "Shared business logic for Family Drug Cabinet"
        homepage = "https://github.com/BuiKent/familyDrugCarbinet"
        version = "1.0.0"
        ios.deploymentTarget = "15.0"
        podfile = project.file("../iosApp/Podfile")
        
        framework {
            baseName = "shared"
            isStatic = true
        }
    }
    */
    
    sourceSets {
        commonMain.dependencies {
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
            implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.6.1")
        }
        
        androidMain.dependencies {
            // Android-specific dependencies if needed
        }
        
        iosMain.dependencies {
            // iOS-specific dependencies if needed
        }
    }
}

android {
    namespace = "com.superkent.familydrugcabinet.shared"
    compileSdk = 36
    defaultConfig {
        minSdk = 24
    }
}
