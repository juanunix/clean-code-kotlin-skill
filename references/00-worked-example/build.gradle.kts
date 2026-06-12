plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ktlint) // formatting + lint (chapter 5)
    alias(libs.plugins.detekt) // static analysis / smell detection (chapter 17)
    application // enables `./gradlew run`
}

group = "com.acme"
version = "1.0.0"

application {
    mainClass.set("com.acme.orders.app.MainKt") // Main.kt -> MainKt
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.kotlin.test.junit5)
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.kotlinx.coroutines.test)
}

kotlin {
    jvmToolchain(21)
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(files("config/detekt/detekt.yml"))
}

tasks.test {
    useJUnitPlatform() // run the whole suite with one command (E2)
    testLogging { events("passed", "skipped", "failed") }
}

// `./gradlew check` runs: ktlintCheck + detekt + test  →  the local quality gate.
tasks.named("check") {
    dependsOn("ktlintCheck", "detekt")
}
