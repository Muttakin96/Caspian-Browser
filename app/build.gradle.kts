import java.io.ByteArrayOutputStream

plugins {
    alias(libs.plugins.android.application)
    id("com.cefrium") version "0.24.0"
}

dependencyLocking {
    lockAllConfigurations()
}

val rustJniLibsDir = layout.projectDirectory.dir("src/main/jniLibs")

val verifyCargoNdk = tasks.register<Exec>("verifyCargoNdk") {
    group = "verification"
    description = "Require the project-pinned cargo-ndk 3.5.4 tool."

    val versionOutput = ByteArrayOutputStream()
    standardOutput = versionOutput
    commandLine("cargo", "ndk", "--version")

    doLast {
        val actualVersion = versionOutput.toString(Charsets.UTF_8.name()).trim()
        check(Regex("""\bcargo-ndk\s+v?3\.5\.4(?:\s|$)""").containsMatchIn(actualVersion)) {
            "Caspian requires cargo-ndk 3.5.4, but found: ${actualVersion.ifBlank { "no version output" }}"
        }
    }
}

val buildRustAndroid = tasks.register<Exec>("buildRustAndroid") {
    group = "build"
    description = "Build Caspian's Rust JNI library for the configured Android ABIs."

    dependsOn(verifyCargoNdk)
    workingDir(rootProject.projectDir)
    commandLine(
        "cargo", "ndk",
        "-t", "arm64-v8a",
        "-t", "armeabi-v7a",
        "-t", "x86_64",
        "-o", rustJniLibsDir.asFile.absolutePath,
        "build", "--release", "-p", "caspian-jni"
    )

    inputs.files(fileTree(rootProject.projectDir) {
        include("Cargo.toml", "rust/**")
    })
    inputs.file(rootProject.file("rust-toolchain.toml"))
    inputs.file(rootProject.file("Cargo.lock"))
    outputs.dir(rustJniLibsDir)
}

tasks.named("preBuild").configure {
    dependsOn(buildRustAndroid)
}

android {
    namespace = "com.revivelabs.caspianbrowser"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.revivelabs.caspianbrowser"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64") }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin {
        compilerOptions { jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17 }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    bundle {
        abi {
            enableSplit = true
        }
    }
}

dependencies {
    implementation(libs.cefrium.sdk) {
        exclude(group = "com.google.android.play")
        exclude(group = "com.google.android.gms", module = "play-services-identity-credentials")
    }
    implementation(libs.libtorrent4j)
    implementation(libs.libtorrent4j.android.arm)
    implementation(libs.libtorrent4j.android.arm64)
    implementation("org.libtorrent4j:libtorrent4j-android-x86_64:${libs.versions.libtorrent4j.get()}")
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.mediarouter)
    implementation(libs.androidx.core)
    implementation(libs.androidx.browser)
}
