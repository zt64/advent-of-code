plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jlleitschuh.gradle.ktlint")
}

kotlin {
    jvmToolchain(26)

    compilerOptions {
        freeCompilerArgs.add("-Xcollection-literals")
    }
}

ktlint {
    ignoreFailures = true
}