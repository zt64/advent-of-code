plugins {
    application

    id("kotlin-common")

    alias(libs.plugins.graalBuildTools)
    alias(libs.plugins.benchmark)
}

application {
    applicationName = "aoc-2026"
    mainClass = "dev.zt64.aoc.MainKt"
    applicationDefaultJvmArgs = listOf("--enable-native-access=ALL-UNNAMED")
}

tasks.run {
    environment("FORCE_COLOR", "1")
}

tasks.withType<JavaExec>().configureEach {
    environment("FORCE_COLOR", "1")
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}

graalvmNative {
    toolchainDetection = true

    binaries {
        named("main") {
            imageName = "aoc-2026"
            buildArgs("-O3", "-march=native")

            resources.autodetect()
        }
    }

    metadataRepository {
        enabled.set(true)
    }
}

dependencies {
    implementation(libs.coroutines)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.clikt)
    implementation(kotlin("reflect"))
    implementation(project(":common"))
    implementation(project(":solution"))
}