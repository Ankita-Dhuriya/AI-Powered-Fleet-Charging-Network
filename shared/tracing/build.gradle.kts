# TODO: Generate the complete contents of this file.
plugins {
    kotlin("jvm") version "2.1.20"
    kotlin("plugin.spring") version "2.1.20"
}

group = "com.aifleet.shared.tracing"
version = providers.gradleProperty("projectVersion").orElse("1.0.0").get()

repositories {
    mavenCentral()
}

dependencies {
    implementation(kotlin("stdlib"))

    implementation("org.springframework:spring-context:6.2.5")
    implementation("org.springframework:spring-web:6.2.5")

    implementation("io.opentelemetry:opentelemetry-api:1.49.0")
    implementation("io.opentelemetry:opentelemetry-sdk:1.49.0")
    implementation("io.opentelemetry:opentelemetry-sdk-trace:1.49.0")
    implementation("io.opentelemetry:opentelemetry-exporter-otlp:1.49.0")
    implementation("io.opentelemetry:opentelemetry-semconv:1.28.0-alpha")

    implementation("org.slf4j:slf4j-api:2.0.17")

    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.12.2")
    testImplementation("org.assertj:assertj-core:3.27.3")
}

kotlin {
    jvmToolchain(21)
}

tasks.test {
    useJUnitPlatform()
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        javaParameters.set(true)
        freeCompilerArgs.addAll("-Xjsr305=strict", "-Xjvm-default=all")
    }
}

tasks.jar {
    archiveBaseName.set("aifleet-shared-tracing")
}