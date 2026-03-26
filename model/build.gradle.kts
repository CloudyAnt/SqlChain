plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

dependencies {
    implementation(libs.spring.boot.starter)
    implementation(libs.jakarta.annotation.api)
    implementation(libs.jakarta.validation.api)
    implementation(libs.commons.collections4)
    implementation(libs.commons.lang3)
    implementation(libs.guava)
    implementation(libs.jackson.databind)
    implementation(libs.swagger.annotation)

    implementation(libs.lombok)
    annotationProcessor(libs.lombok)
    annotationProcessor(libs.swagger.annotation)
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}