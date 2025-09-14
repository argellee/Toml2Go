plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.1.0"
    id("org.jetbrains.intellij.platform") version "2.5.0"
}

group = "com.argel"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

// Configure IntelliJ Platform Gradle Plugin
// Read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin.html
dependencies {
    intellijPlatform {
//        create("IC", "2025.1")
        goland("2025.2")

        testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Platform)

        //local("/Users/shenshen/Applications/GoLand.app")
        // Add necessary plugin dependencies for compilation here, example:
        // bundledPlugin("com.intellij.java")

        bundledPlugin("org.jetbrains.plugins.go")
        plugin("org.toml.lang:252.23892.464")

        // 添加 Plugin Verifier 依赖
        pluginVerifier()
    }

    // Kotlin 标准库
    implementation("org.jetbrains.kotlin:kotlin-stdlib:1.9.0")

    // 协程核心库（版本需严格匹配 Kotlin 2.1.0，应该使用 1.9.0 或更高版本）
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")

    // 协程调试库（与核心库版本一致）
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-debug:1.9.0")


}

intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "251"
        }

        changeNotes = """
            Initial version
        """.trimIndent()
    }

    pluginVerification {
        ides {
            ide("GO", "2025.2")
        }
    }
}

tasks {
    // Set the JVM compatibility versions
    withType<JavaCompile> {
        sourceCompatibility = "21"
        targetCompatibility = "21"
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }
}
