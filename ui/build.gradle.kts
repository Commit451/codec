import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.compose)
    alias(libs.plugins.composeCompiler)
}

group = "com.composevst"
version = "0.1.0"

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

kotlin {
    compilerOptions {
        // Preserve the original Kotlin compiler's default bytecode target.
        jvmTarget.set(JvmTarget.JVM_1_8)
    }
}

// Native package formats are validated against the host OS at configuration
// time, so only declare the ones valid for the current platform.
val hostOs = System.getProperty("os.name").lowercase()
val hostTargetFormats = when {
    hostOs.contains("mac") -> arrayOf(TargetFormat.Dmg, TargetFormat.Pkg)
    hostOs.contains("win") -> arrayOf(TargetFormat.Msi, TargetFormat.Exe)
    else -> arrayOf(TargetFormat.Deb, TargetFormat.Rpm, TargetFormat.AppImage)
}

// Keep the existing runtime and native targets independent of the build plugin.
val hostArch = when (val arch = System.getProperty("os.arch")) {
    "x86_64", "amd64" -> "x64"
    "aarch64", "arm64" -> "arm64"
    else -> error("Unsupported desktop architecture: $arch")
}
val desktopRuntime = when {
    hostOs.contains("mac") -> if (hostArch == "arm64") libs.composeDesktopMacosArm64 else libs.composeDesktopMacosX64
    hostOs.contains("linux") -> if (hostArch == "arm64") libs.composeDesktopLinuxArm64 else libs.composeDesktopLinuxX64
    hostOs.contains("win") && hostArch == "x64" -> libs.composeDesktopWindowsX64
    else -> error("Unsupported desktop platform: $hostOs/$hostArch")
}

dependencies {
    implementation(desktopRuntime)
    implementation(libs.composeMaterial3)
    implementation(libs.coroutinesCore)
}

compose.desktop {
    application {
        mainClass = "com.composevst.MainKt"

        nativeDistributions {
            targetFormats(*hostTargetFormats)
            packageName = "compose-vst-ui"
            packageVersion = "1.0.0"
            // Compose 1.13 strips bundled JRE fonts by default; retain them.
            stripJreFonts = false
        }
    }
}
