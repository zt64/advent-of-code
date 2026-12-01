plugins {
    alias(libs.plugins.kotlin)
    alias(libs.plugins.ktlint)
}

kotlin {
    jvmToolchain(25)
}

dependencies {
    implementation(project(":util"))
}