import org.jlleitschuh.gradle.ktlint.KtlintExtension
import org.jlleitschuh.gradle.ktlint.KtlintPlugin

plugins {
    alias(libs.plugins.kotlin) apply false
    alias(libs.plugins.ktlint) apply false
}

subprojects {
    plugins.withType<KtlintPlugin>().configureEach {
        extensions.configure<KtlintExtension> {
            ignoreFailures = true
        }
    }
}