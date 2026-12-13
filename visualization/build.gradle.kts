plugins {
    id("kotlin-common")
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
}

dependencies {
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.runtime)

    implementation(project(":util"))
}

compose.desktop {
    application {
        mainClass = "dev.zt64.aoc.ui.MainKt"

        nativeDistributions {
            packageName = "AOC in Compose"
        }
    }
}