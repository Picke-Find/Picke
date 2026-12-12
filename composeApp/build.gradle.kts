import groovy.json.JsonOutput
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import java.io.StringReader
import java.net.URI
import java.util.Properties

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
}

val appConfigKeys = listOf(
    "KAKAO_REST_API_KEY",
    "KAKAO_DEBUG_APPKEY",
    "KAKAO_JS_KEY",
    "GOOGLE_WEB_CLIENT_ID",
    "GOOGLE_OAUTH_REDIRECT_URL",
    "TERMS_OF_SERVICE_URL",
    "PRIVACY_POLICY_URL",
    "WEB_BASE_URL"
)

val releaseTaskMarkers = listOf("Distribution", "Production", "Release")
val isReleaseBuild = gradle.startParameter.taskNames.any { taskName ->
    releaseTaskMarkers.any { marker -> taskName.contains(marker, ignoreCase = true) }
} || providers.environmentVariable("CONFIGURATION").orNull == "Release"
val apiBaseUrlKey = when (val apiServer = providers.gradleProperty("picke.apiServer").orNull) {
    null -> if (isReleaseBuild) "BASE_URL_RELEASE" else "BASE_URL_DEBUG"
    "debug" -> "BASE_URL_DEBUG"
    "release" -> "BASE_URL_RELEASE"
    else -> throw GradleException("picke.apiServer는 debug 또는 release만 쓸 수 있습니다: $apiServer")
}

abstract class GenerateAppConfigTask : DefaultTask() {
    @get:Input
    abstract val values: MapProperty<String, String>

    @get:Input
    abstract val debug: Property<Boolean>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @get:Input
    abstract val iosValues: MapProperty<String, String>

    @get:OutputFile
    abstract val iosConfigFile: RegularFileProperty

    @TaskAction
    fun generate() {
        val constants = values.get().toSortedMap().entries.joinToString("\n") { (key, value) ->
            val escaped = value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("$", "\\$")
            "    const val $key: String = \"$escaped\""
        }
        val file = outputDir.get().file("com/picke/config/AppConfig.kt").asFile
        file.parentFile.mkdirs()
        val debugConstant = "    const val IS_DEBUG: Boolean = ${debug.get()}"
        file.writeText(
            "package com.picke.config\n\nobject AppConfig {\n$constants\n$debugConstant\n}"
        )
        val iosSettings = iosValues.get()
            .toSortedMap().entries.joinToString("\n") { (key, value) -> "$key=$value" }
        iosConfigFile.get().asFile.writeText(iosSettings)
    }
}

abstract class GenerateAppLinkFilesTask : DefaultTask() {
    @get:Input
    abstract val androidPackageName: Property<String>

    @get:Input
    abstract val androidCertFingerprints: ListProperty<String>

    @get:Input
    abstract val iosAppId: Property<String>

    @get:Input
    abstract val linkPaths: ListProperty<String>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val wellKnownDir = outputDir.get().dir(".well-known").asFile
        wellKnownDir.mkdirs()
        val assetLinks = listOf(
            mapOf(
                "relation" to listOf("delegate_permission/common.handle_all_urls"),
                "target" to mapOf(
                    "namespace" to "android_app",
                    "package_name" to androidPackageName.get(),
                    "sha256_cert_fingerprints" to androidCertFingerprints.get()
                )
            )
        )
        File(wellKnownDir, "assetlinks.json").writeText(JsonOutput.toJson(assetLinks))
        val appSiteAssociation = mapOf(
            "applinks" to mapOf(
                "apps" to emptyList<String>(),
                "details" to listOf(mapOf("appID" to iosAppId.get(), "paths" to linkPaths.get()))
            )
        )
        File(wellKnownDir, "apple-app-site-association")
            .writeText(JsonOutput.toJson(appSiteAssociation))
    }
}

val localPropertiesText = providers.fileContents(
    rootProject.layout.projectDirectory.file("local.properties")
).asText
val localProperties = localPropertiesText.orElse("").map { text ->
    Properties().apply { load(StringReader(text)) }
}

val generateAppConfig = tasks.register<GenerateAppConfigTask>("generateAppConfig") {
    values.set(
        localProperties.map { properties ->
            appConfigKeys.associateWith { key -> properties.getProperty(key, "") } +
                ("API_BASE_URL" to properties.getProperty(apiBaseUrlKey, ""))
        }
    )
    debug.set(!isReleaseBuild)
    outputDir.set(layout.buildDirectory.dir("generated/appConfig/kotlin"))
    iosValues.set(
        localProperties.map { properties ->
            mapOf(
                "KAKAO_APP_KEY" to properties.getProperty("KAKAO_DEBUG_APPKEY", ""),
                "WEB_LINK_HOST" to URI(properties.getProperty("WEB_BASE_URL", "")).host.orEmpty(),
                "APP_LINK_HOST" to properties.getProperty("APP_LINK_HOST", "")
            )
        }
    )
    iosConfigFile.set(
        rootProject.layout.projectDirectory.file("iosApp/Configuration/Local.xcconfig")
    )
}

val iosProjectConfig = providers.fileContents(
    rootProject.layout.projectDirectory.file("iosApp/Configuration/Config.xcconfig")
).asText.orElse("").map { text ->
    text.lines()
        .filter { line -> '=' in line && !line.startsWith("#") }
        .associate { line -> line.substringBefore('=').trim() to line.substringAfter('=').trim() }
}

val generateAppLinkFiles = tasks.register<GenerateAppLinkFilesTask>("generateAppLinkFiles") {
    androidPackageName.set("com.picke.app")
    androidCertFingerprints.set(
        localProperties.map { properties ->
            properties.getProperty("ANDROID_APP_LINK_SHA256", "")
                .split(",")
                .map { fingerprint -> fingerprint.trim() }
                .filter { fingerprint -> fingerprint.isNotEmpty() }
        }
    )
    iosAppId.set(
        iosProjectConfig.map { config ->
            "${config["TEAM_ID"].orEmpty()}.${config["BUNDLE_ID"].orEmpty()}"
        }
    )
    linkPaths.set(listOf("/recap/*", "/battle/*"))
    outputDir.set(layout.buildDirectory.dir("generated/appLinks/resources"))
}

kotlin {
    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    applyDefaultHierarchyTemplate {
        common {
            group("mobile") {
                withCompilations { compilation -> compilation.target.name == "android" }
                group("ios")
            }
        }
    }

    androidLibrary {
        namespace = "com.picke.shared"
        compileSdk = libs.versions.androidCompileSdk.get().toInt()
        minSdk = libs.versions.androidMinSdk.get().toInt()
        androidResources {
            enable = true
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { target ->
        target.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        outputModuleName.set("picke")
        browser {
            commonWebpackConfig {
                outputFileName = "picke.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        commonMain {
            kotlin.srcDir(generateAppConfig.map { it.outputDir })
            dependencies {
                implementation(project(":domain"))
                implementation(project(":data"))
                implementation(libs.compose.runtime)
                implementation(libs.compose.foundation)
                implementation(libs.compose.ui)
                implementation(libs.compose.ui.tooling.preview)
                implementation(libs.compose.material3)
                implementation(libs.compose.components.resources)
                implementation(libs.jetbrains.lifecycle.viewmodel.compose)
                implementation(libs.jetbrains.lifecycle.runtime.compose)
                implementation(libs.jetbrains.navigation.compose)
                implementation(libs.jetbrains.navigationevent.compose)
                implementation(libs.koin.core)
                implementation(libs.koin.compose)
                implementation(libs.koin.compose.viewmodel)
                implementation(libs.coil.compose)
                implementation(libs.coil.network.ktor3)
                implementation(libs.androidx.paging.common)
                implementation(libs.androidx.paging.compose)
                implementation(libs.kotlinx.datetime)
            }
        }
        androidMain {
            dependencies {
                implementation(libs.androidx.media3.exoplayer)
                implementation(libs.kakao.sdk.user)
                implementation(libs.kakao.sdk.share)
                implementation(libs.androidx.activity.compose)
                implementation(libs.androidx.credentials)
                implementation(libs.androidx.credentials.play.services.auth)
                implementation(libs.google.googleid)
                implementation(libs.google.play.services.auth)
            }
        }
        matching { it.name.startsWith("ios") }.configureEach {
            languageSettings {
                optIn("kotlinx.cinterop.ExperimentalForeignApi")
                optIn("kotlinx.cinterop.BetaInteropApi")
            }
        }
        wasmJsMain {
            resources.srcDir(generateAppLinkFiles.map { it.outputDir })
            languageSettings {
                optIn("kotlin.js.ExperimentalWasmJsInterop")
            }
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.ui.tooling)
}

compose.resources {
    packageOfResClass = "com.picke.resources"
}