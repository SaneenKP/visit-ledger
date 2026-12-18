plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
    android {
        namespace = "com.saneenkp.fieldlog.shared"
        compileSdk { version = release(37) { minorApiLevel = 1 } }
        minSdk = 26
        androidResources.enable = true
    }
    iosArm64()
    iosSimulatorArm64()

    sourceSets.commonMain.dependencies {
        implementation("org.jetbrains.compose.material3:material3:1.13.0")
        implementation("org.jetbrains.compose.components:components-resources:1.13.0")
    }
}

compose.resources {
    packageOfResClass = "com.saneenkp.fieldlog.resources"
}
