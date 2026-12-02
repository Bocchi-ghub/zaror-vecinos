plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}
android {
    namespace = "com.example.zarorvecinos"
    compileSdk { version = release(37) }
    defaultConfig {
        applicationId = "com.example.zarorvecinos"
        minSdk = 24
        targetSdk = 37
        versionCode = 3
        versionName = "1.0-mvp"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    // Llave de firma del APK release (proyecto académico: la llave y su clave se entregan en el repositorio).
    signingConfigs {
        create("release") {
            storeFile = file("zaror-vecinos.jks")
            storePassword = "ZarorVecinos2026"
            keyAlias = "zaror"
            keyPassword = "ZarorVecinos2026"
        }
    }
    buildTypes {
        debug { enableUnitTestCoverage = true }
        release { signingConfig = signingConfigs.getByName("release") }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures { compose = true }
}
dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.junit)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // ViewModel en Jetpack Compose
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    // Pruebas unitarias (JUnit + MockK + Corrutinas)
    testImplementation("junit:junit:4.13.2")
    testImplementation("io.mockk:mockk:1.14.3")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
    // Implementación real de org.json para que FormularioCodec funcione en pruebas locales (JVM)
    testImplementation("org.json:json:20250517")
}
