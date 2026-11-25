import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import java.io.StringReader
import java.util.Properties

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

val appConfigKeys = listOf(
    "API_BASE_URL",
    "SCENARIO_TEST_AUDIO_URL_A",
    "SCENARIO_TEST_AUDIO_URL_B"
)

abstract class GenerateAppConfigTask : DefaultTask() {
    @get:Input
    abstract val values: MapProperty<String, String>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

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
        file.writeText("package com.picke.config\n\nobject AppConfig {\n$constants\n}")
    }
}

val localPropertiesText = providers.fileContents(
    rootProject.layout.projectDirectory.file("local.properties")
).asText

val generateAppConfig = tasks.register<GenerateAppConfigTask>("generateAppConfig") {
    values.set(
        localPropertiesText.orElse("").map { text ->
            val properties = Properties()
            properties.load(StringReader(text))
            appConfigKeys.associateWith { key -> properties.getProperty(key, "") }
        }
    )
    outputDir.set(layout.buildDirectory.dir("generated/appConfig/kotlin"))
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
            kotlin.srcDir(rootProject.file("synced/theme"))
            dependencies {
                implementation(project(":domain"))
                implementation(libs.compose.runtime)
                implementation(libs.compose.foundation)
                implementation(libs.compose.ui)
                implementation(libs.compose.ui.tooling.preview)
                implementation(libs.compose.material3)
                implementation(libs.compose.components.resources)
                implementation(libs.jetbrains.lifecycle.viewmodel.compose)
                implementation(libs.jetbrains.lifecycle.runtime.compose)
                implementation(libs.kotlinx.serialization.json)
                implementation(libs.ktor.client.core)
                implementation(libs.ktor.client.content.negotiation)
                implementation(libs.ktor.serialization.kotlinx.json)
                implementation(libs.multiplatform.settings)
            }
        }
        androidMain {
            dependencies {
                implementation(libs.androidx.media3.exoplayer)
                implementation(libs.ktor.client.okhttp)
            }
        }
        iosMain {
            dependencies {
                implementation(libs.ktor.client.darwin)
            }
        }
        wasmJsMain {
            dependencies {
                implementation(libs.ktor.client.js)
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