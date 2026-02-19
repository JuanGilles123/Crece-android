// Top-level build file where you can add configuration options common to all sub-projects/modules.
// AGP 9.0 includes Kotlin; do not apply org.jetbrains.kotlin.android separately.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.compose.compiler) apply false
}
