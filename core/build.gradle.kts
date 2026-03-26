plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

dependencies {
    implementation(project(":model"))
    implementation(libs.jakarta.annotation.api)
    implementation(libs.mybatis.starter)
    implementation(libs.guava)
    implementation(libs.commons.lang3)
    implementation(libs.reflections)

    implementation(libs.lombok)
    annotationProcessor(libs.lombok)
    testImplementation(libs.mokito.core)
    testImplementation("org.mockito:mockito-junit-jupiter:5.23.0")
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}