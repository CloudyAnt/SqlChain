plugins {
    id("java")
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ktlint)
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
    apply(plugin = "org.jlleitschuh.gradle.ktlint")

    // Versions are managed via Gradle Version Catalog (gradle/libs.versions.toml)
    var libs = rootProject.libs
    dependencies {
        implementation(libs.kotlin.reflect)
        testCompileOnly(libs.lombok)
        testAnnotationProcessor(libs.lombok)
        testImplementation(kotlin("test"))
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
}
