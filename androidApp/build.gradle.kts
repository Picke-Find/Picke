import java.io.StringReader
import java.net.URI
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.google.services)
}

val localProperties = Properties().apply {
    val text =
        providers.fileContents(rootProject.layout.projectDirectory.file("local.properties")).asText.orNull
    if (text != null) load(StringReader(text))
}

android {
    namespace = "com.picke.app"
    compileSdk = libs.versions.androidCompileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.picke.app"
        minSdk = libs.versions.androidMinSdk.get().toInt()
        targetSdk = libs.versions.androidTargetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0"

        manifestPlaceholders["kakaoDebugAppKey"] =
            localProperties.getProperty("KAKAO_DEBUG_APPKEY", "")
        manifestPlaceholders["webLinkHost"] =
            URI(localProperties.getProperty("WEB_BASE_URL", "")).host.orEmpty()
        manifestPlaceholders["appLinkHost"] = localProperties.getProperty("APP_LINK_HOST", "")
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".kmp"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":composeApp"))
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.androidx.activity.compose)
    implementation(libs.kakao.sdk.user)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
}