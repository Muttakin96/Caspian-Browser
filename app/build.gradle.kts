plugins {
    alias(libs.plugins.android.application)
    id("com.cefrium") version "0.24.0"
}

val rustJniLibsDir = layout.projectDirectory.dir("src/main/jniLibs")

val buildRustAndroid by tasks.registering(Exec::class) {
    group = "build"
    description = "Build Arcane's Rust JNI library for the configured Android ABIs."

    workingDir(rootProject.projectDir)
    commandLine(
        "cargo", "ndk",
        "-t", "arm64-v8a",
        "-t", "armeabi-v7a",
        "-t", "x86_64",
        "-o", rustJniLibsDir.asFile.absolutePath,
        "build", "--release", "-p", "arcane-jni"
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
    namespace = "com.revivelabs.arcanebrowser"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.revivelabs.arcanebrowser"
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
}

dependencies {
    implementation(libs.cefrium.sdk)
    implementation(libs.libtorrent4j)
    implementation(libs.libtorrent4j.android.arm)
    implementation(libs.libtorrent4j.android.arm64)
    implementation(libs.libtorrent4j.android.x86_64)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.mediarouter)
    implementation(libs.androidx.core)
    implementation(libs.androidx.browser)
}
