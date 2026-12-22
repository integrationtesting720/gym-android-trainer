plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.gymmis.trainer"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.gymmis.trainer"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        val endpoint = providers.gradleProperty("gymApiUrl").orElse("https://example.invalid/").get()
        buildConfigField("String", "API_URL", "\"" + endpoint + "\"")
    }
    buildTypes {
        debug {
            val endpoint = providers.gradleProperty("gymDebugApiUrl").orElse("http://10.0.2.2:6000/").get()
            buildConfigField("String", "API_URL", "\"" + endpoint + "\"")
        }
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
}

apply(from = "forge-tokens.gradle.kts")

android.sourceSets["main"].java.srcDir(layout.buildDirectory.dir("generated/forge/kotlin"))
android.sourceSets["main"].res.srcDir(layout.buildDirectory.dir("generated/forge/res"))
tasks.named("preBuild").configure { dependsOn("generateForgeTokens") }
