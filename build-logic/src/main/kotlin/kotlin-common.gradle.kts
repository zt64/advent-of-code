plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jlleitschuh.gradle.ktlint")
}

kotlin {
    jvmToolchain(26)

    compilerOptions {
        freeCompilerArgs.addAll(
            "-Xcollection-literals",
            "-Xcompanion-blocks-and-extensions",
            "-Xcompanion-blocks",
            "-Xfull-value-classes",
            "-Xcontext-sensitive-resolution"
        )
    }
}

ktlint {
    ignoreFailures = true
}