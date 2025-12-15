# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# --- Gson Rules ---
# Gson uses generic type information stored in a class file when working with fields. ProGuard
# removes such information by default, so configure it to keep all of it.
-keepattributes Signature

# Utils
-keep class com.superkent.familydrugcabinet.data.DataBackupManager** { *; }
-keep class com.superkent.familydrugcabinet.data.local.DatabaseSeeder** { *; }

# Entities - Required for Gson serialization/deserialization in Backup & Seeder
-keep class com.superkent.familydrugcabinet.data.local.entity.** { *; }

# Room
-keep class androidx.room.support.v2.** { *; }
-keep interface androidx.room.** { *; }
-dontwarn androidx.room.paging.**

# Compose
-keepattributes *Annotation*
-keepclassmembers class * {
    @androidx.compose.runtime.Composable *;
}

# --- Google Play Billing ---
-keep class com.android.vending.billing.**
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.**

# --- KotlinX DateTime ---
-keep class kotlinx.datetime.** { *; }
-dontwarn kotlinx.datetime.**