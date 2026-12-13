import org.gradle.testing.jacoco.tasks.JacocoReport

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    jacoco
}

android {
    namespace = "cl.corpaliv.albalab"
    compileSdk = 36
    defaultConfig {
        applicationId = "cl.corpaliv.albalab"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildTypes {
        debug {
            // Genera el archivo .exec que usa jacocoTestReport.
            enableUnitTestCoverage = true
        }
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions { jvmTarget = "11" }
    buildFeatures {
        compose = true
    }
    testOptions { unitTests.isReturnDefaultValues = true }
}
dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.tooling.preview)
    debugImplementation(libs.androidx.compose.tooling)
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
}

// Cobertura de las pruebas unitarias (JVM). Excluye UI, modelos y código Android.
tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")
    group = "verification"
    description = "Genera el reporte HTML de cobertura de las pruebas unitarias."

    reports {
        xml.required.set(true)
        html.required.set(true)
    }

    val excluir = listOf(
        "cl/corpaliv/albalab/ui/**",
        "cl/corpaliv/albalab/MainActivity*",
        "cl/corpaliv/albalab/ComposableSingletons**",
        "cl/corpaliv/albalab/data/**",
        "cl/corpaliv/albalab/util/Imagenes*",
        "**/R.class",
        "**/R$*.class",
        "**/BuildConfig.*"
    )

    val buildDir = layout.buildDirectory.get().asFile
    classDirectories.setFrom(
        files(
            fileTree(buildDir.resolve("tmp/kotlin-classes/debug")) {
                exclude(*excluir.toTypedArray())
            },
            fileTree(buildDir.resolve("intermediates/javac/debug/classes")) {
                exclude(*excluir.toTypedArray())
            }
        )
    )
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(
        fileTree(buildDir.resolve("outputs/unit_test_code_coverage/debugUnitTest")) {
            include("testDebugUnitTest.exec")
        }
    )
}
