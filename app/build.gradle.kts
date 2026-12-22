plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.anis.app"
    // Compose 1.13.x requires 37.1: the platform package is versioned now (android-37.1), and the
    // minor part is a separate property. targetSdk is untouched and stays 36.
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        // The installed id is com.anis.app2. A Galaxy S23 refused the same build under com.anis.app
        // twice while an empty app with that id installed fine, so the id moved rather than the phone.
        // Overridable for a side-by-side test install: -PappId=<id>.
        applicationId = (findProperty("appId") as String?) ?: "com.anis.app2"
        minSdk = 24
        targetSdk = 36
        // Starts well above the old v19 build (versionCode 9) so no future build can be a downgrade.
        versionCode = 103
        // Build 1 of the 3.0 line: the shell, the prayer screens and the nine-screen design pass.
        // Not a store release.
        versionName = "3.0.0-alpha2"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            // Renders are written where -Danis.screenshot.dir points; without it the tests only assert.
            all {
                it.systemProperty("anis.screenshot.dir", System.getProperty("anis.screenshot.dir") ?: "")
                // The render tests hold a bitmap per screen. This box has 2 GB and no swap, shared with
                // the Gradle JVM, so the test JVM gets 900m and a fresh fork every few classes instead
                // of one long-lived heap: without that the process is killed with SIGKILL mid-run.
                // Overridable for small machines: CI runs the default, a 2 GB laptop can pass
                // -PtestHeap=650m -PtestForkEvery=4 and still run the whole suite.
                it.maxHeapSize = (findProperty("testHeap") as String?) ?: "900m"
                it.forkEvery = ((findProperty("testForkEvery") as String?) ?: "6").toLong()
            }
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.session)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.paging.runtime)
    implementation(libs.androidx.paging.compose)
    implementation(libs.play.services.location)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.adhan)
    implementation(libs.androidx.glance.appwidget)
    testImplementation(libs.junit)
    testImplementation("org.robolectric:robolectric:4.16.1")
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
