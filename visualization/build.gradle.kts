plugins {
    id("kotlin-common")
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
}

dependencies {
    implementation(libs.compose.material3)
    implementation(libs.compose.runtime)
}