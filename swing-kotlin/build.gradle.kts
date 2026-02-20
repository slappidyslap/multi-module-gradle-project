plugins {
    // Apply the shared build logic from a convention plugin.
    // The shared code is located in `buildSrc/src/main/kotlin/java.gradle.kts`.
    id("buildsrc.convention.kotlin")

    // Apply the Application plugin to add support for building an executable JVM application.
    application
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.10.2")
    implementation(libs.kotlinxCoroutines)
}

application {
    mainClass = "kg.musabaev.AppKt"
}
