plugins {
    id("java")
    alias(libs.plugins.kotlin.jvm)
}

group = "cn.itscloudy"
version = project.version // read from gradle.properties

allprojects {
    repositories {
        maven {
            url = uri("https://maven.aliyun.com/repository/central")
        }
        mavenCentral()
    }
}

subprojects {
    apply(plugin = "java")
    apply(plugin = "org.jetbrains.kotlin.jvm")

    // Versions are managed via Gradle Version Catalog (gradle/libs.versions.toml)
    var libs = rootProject.libs
    dependencies {
        testCompileOnly(libs.lombok)
        testAnnotationProcessor(libs.lombok)
    }

    tasks.test {
        useJUnitPlatform()
    }

    java {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(21))
        }
    }
    kotlin {
        jvmToolchain(21)
    }

    // This repository publishes library modules rather than runnable apps.
    // When Spring Boot plugin is present, disable executable bootJar packaging
    // so Gradle does not try to resolve a non-existent main class.
    pluginManager.withPlugin("org.springframework.boot") {
        tasks.named("bootJar") {
            enabled = false
        }
        tasks.named("jar") {
            enabled = true
        }
    }
}
