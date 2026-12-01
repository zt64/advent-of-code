plugins {
    application

    alias(libs.plugins.kotlin)
    alias(libs.plugins.ktlint)
    id("org.graalvm.buildtools.native") version "0.10.4"
}

val jvmVersion = 25

kotlin {
    jvmToolchain(jvmVersion)
}

application {
    mainClass = "dev.zt64.aoc.MainKt"
}

graalvmNative {
    toolchainDetection = true

    binaries {
        named("main") {
            javaLauncher.set(
                javaToolchains.launcherFor {
                    languageVersion.set(JavaLanguageVersion.of(jvmVersion))
                    vendor.set(JvmVendorSpec.matching("Oracle"))
                }
            )

            buildArgs("-O3")

            resources.autodetect()
        }
    }
}

dependencies {
    implementation(libs.coroutines)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.clikt)
    implementation(project(":solution"))
}