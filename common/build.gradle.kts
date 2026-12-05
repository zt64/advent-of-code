plugins {
    alias(libs.plugins.kotlin)
    alias(libs.plugins.ktlint)
}

val jvmVersion = 25

kotlin {
    jvmToolchain(jvmVersion)
}