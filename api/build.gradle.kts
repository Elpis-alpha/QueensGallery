plugins {
    id("org.springframework.boot") version "4.1.2"
    id("io.spring.dependency-management") version "1.1.7"
    kotlin("jvm") version "2.3.21"
    kotlin("plugin.spring") version "2.3.21"
}

group = "com"
version = "1.0.0"

java {
    toolchain { languageVersion = JavaLanguageVersion.of(21) }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xjsr305=strict")
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-mail")
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.flywaydb:flyway-database-postgresql")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-api:3.2.0")

    implementation("com.amazonaws:aws-lambda-java-core:1.4.1")
    implementation("com.amazonaws.serverless:aws-serverless-java-container-springboot4:3.0.5")
    implementation("io.awspring.cloud:spring-cloud-aws-starter-secrets-manager:4.2.1")

    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("tools.jackson.module:jackson-module-kotlin")

    implementation("org.jdbi:jdbi3-core:3.55.0")
    implementation("org.jdbi:jdbi3-kotlin:3.55.0")
    runtimeOnly("org.postgresql:postgresql")

    implementation("com.squareup.okhttp3:okhttp:5.5.1")
    implementation("com.google.code.gson:gson")
    implementation("org.json:json:20250517")
    implementation("org.mindrot:jbcrypt:0.4")
    implementation("io.github.oshai:kotlin-logging-jvm:8.0.4")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

springBoot {
    mainClass.set("com.queensgallery.QueensgalleryApplicationKt")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.bootRun {
    args("--spring.profiles.active=dev")
}

// Lambda package: a flat zip (classes and resources at the root, jars under lib/).
val lambdaZip by tasks.registering(Zip::class) {
    group = "build"
    archiveClassifier = "lambda"
    from(tasks.compileKotlin)
    from(tasks.processResources)
    into("lib") { from(configurations.runtimeClasspath) }
}
