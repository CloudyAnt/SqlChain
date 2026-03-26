plugins {
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

dependencies {
    implementation(project(":model"))
    implementation(project(":core"))
    implementation(libs.spring.boot.starter)
    implementation(libs.mybatis.starter)
    implementation(libs.lombok)
    implementation(libs.guava)
    implementation(libs.reflections)
    annotationProcessor(libs.lombok)
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}