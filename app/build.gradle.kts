import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val localConfig = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
val supabaseUrl = localConfig.getProperty("SUPABASE_URL", "").trim()
val publishableKey = localConfig.getProperty("SUPABASE_PUBLISHABLE_KEY", "").trim()
require(
    (supabaseUrl.isEmpty() && publishableKey.isEmpty()) ||
        (supabaseUrl.matches(Regex("https://[a-z0-9-]+[.]supabase[.]co")) &&
            publishableKey.matches(Regex("sb_publishable_[A-Za-z0-9_-]+")))
) { "Configure SUPABASE_URL e SUPABASE_PUBLISHABLE_KEY em local.properties com a URL do projeto e a chave publicável." }

android {
    namespace = "com.ricardocarvalho.mapacampusrussas"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.ricardocarvalho.mapacampusrussas"
        minSdk = 26
        targetSdk = 35
        buildConfigField("String", "SUPABASE_URL", "\"${supabaseUrl}\"")
        buildConfigField("String", "SUPABASE_PUBLISHABLE_KEY", "\"${publishableKey}\"")
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    sourceSets["androidTest"].assets.srcDir(project(":shared").file("schemas"))

    testOptions.unitTests.all {
        it.systemProperty("liveCatalog", providers.gradleProperty("liveCatalog").orElse("false").get())
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.koin.android)
    implementation(libs.work)

    implementation(libs.ktor.okhttp)
    implementation(libs.coroutines.android)

    implementation(libs.location)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.compose)
    implementation(libs.androidx.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
