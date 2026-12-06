import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(project(":shared"))

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)
    implementation(libs.kotlinx.datetime)
    implementation(libs.compose.uiToolingPreview)
    implementation(libs.androidx.material3.desktop)
    implementation(libs.androidx.runtime.desktop)
    testImplementation(kotlin("test"))
}

compose.desktop {
    application {
        mainClass = "com.example.wkgp_front.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "com.example.wkgp_front"
            packageVersion = "1.0.0"
        }
    }
}
repositories {
    mavenCentral()
    google()
}
kotlin {
    jvmToolchain(21)
}