plugins {
    alias(libs.plugins.kotlin)
    alias(libs.plugins.ktlint)
}

kotlin {
    jvmToolchain(25)
    compilerOptions {
        freeCompilerArgs.add("-Xcollection-literals")
    }
}

dependencies {
    implementation(project(":common"))
    implementation(project(":util"))
}