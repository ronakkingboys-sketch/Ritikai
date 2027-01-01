package com.example.data.analyzer

import com.example.data.model.SampleWorkspace

object SampleWorkspaces {
    val all: List<SampleWorkspace> = listOf(
        SampleWorkspace(
            id = "sample_android_full",
            name = "Android App Sample",
            descriptionEn = "Kotlin + Gradle + Manifest snippet with common security, dependency, and build issues",
            descriptionHi = "Kotlin + Gradle + Manifest sample — security, dependency और build issues के साथ",
            fileName = "PaymentScreen.kt",
            code = """
package com.demo.payments

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import androidx.room.Database

// Sample API configuration (for static scanner testing)
const val API_KEY = "AIzaSyDEMOKEY_REPLACE_BEFORE_RELEASE_12345"
const val BASE_URL = "http://api.demo-payments.local/v1/"

@Composable
fun PaymentScreen(userToken: String?) {
    val safeHeader = userToken!!
    GlobalScope.launch {
        try {
            val client = Retrofit.Builder().baseUrl(BASE_URL).build()
            println("Charging with header: " + safeHeader + client)
        } catch (e: Exception) {
        }
    }
    Image(painter = null, contentDescription = null)
    Button(onClick = { TODO("Handle checkout") }) {
        Text("Pay Now")
    }
}
            """.trimIndent()
        ),
        SampleWorkspace(
            id = "sample_gradle",
            name = "Gradle Config Sample",
            descriptionEn = "build.gradle.kts with legacy plugins, low minSdk, and missing catalog practices",
            descriptionHi = "build.gradle.kts sample — पुराने plugins, low minSdk और deprecated repos के साथ",
            fileName = "app/build.gradle.kts",
            code = """
plugins {
    id("com.android.application")
    id("kotlin-android-extensions")
    id("kotlin-kapt")
}

repositories {
    jcenter()
    google()
    mavenCentral()
}

android {
    compileSdk = 34
    defaultConfig {
        applicationId = "com.demo.legacy"
        minSdk = 19
        targetSdk = 34
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.9.0")
    kapt("androidx.room:room-compiler:2.5.0")
    implementation("com.squareup.okhttp3:okhttp:4.9.0")
}
            """.trimIndent()
        ),
        SampleWorkspace(
            id = "sample_manifest",
            name = "AndroidManifest Sample",
            descriptionEn = "Manifest with cleartext traffic, debuggable flag, and broad storage permissions",
            descriptionHi = "Manifest sample — cleartext HTTP, debuggable और broad storage permissions के साथ",
            fileName = "AndroidManifest.xml",
            code = """
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
    <uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />

    <application
        android:debuggable="true"
        android:usesCleartextTraffic="true"
        android:allowBackup="true">
        <activity
            android:name=".AdminExportActivity"
            android:exported="true" />
        <receiver
            android:name=".SyncReceiver"
            android:exported="true" />
    </application>
</manifest>
            """.trimIndent()
        )
    )
}
