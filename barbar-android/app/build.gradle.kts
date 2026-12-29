plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.barbar.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.barbar.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        // 10.0.2.2 maps to host localhost from Android Emulator; change to your LAN IP for physical devices
        buildConfigField("String", "API_BASE_URL", "\"http://10.0.2.2:4010/api/v1/\"")
        // Razorpay Sandbox Public Key (Safe in client app — secret stays on Node.js backend only)
        buildConfigField("String", "RAZORPAY_KEY_ID", "\"rzp_test_Sp0LlL0luv7p8B\"")
    }

    // Two independent APKs from one codebase: Customer App (B2C+C2B) & Salon Partner App (B2C+C2B)
    flavorDimensions += "appMode"
    productFlavors {
        create("customer") {
            dimension = "appMode"
            applicationIdSuffix = ".customer"
            buildConfigField("String", "APP_FLAVOR", "\"CUSTOMER\"")
            resValue("string", "app_name", "Barbar")
        }
        create("salon") {
            dimension = "appMode"
            applicationIdSuffix = ".salon"
            buildConfigField("String", "APP_FLAVOR", "\"SALON\"")
            resValue("string", "app_name", "Barbar Partner")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.osmdroid.android)
    implementation("com.razorpay:checkout:1.6.40")

    debugImplementation(libs.androidx.ui.tooling)
}
