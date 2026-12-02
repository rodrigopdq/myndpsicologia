plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "br.edu.pucgoias.mynd"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "br.edu.pucgoias.mynd"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Endereço da API no Render. A barra no final é obrigatória para o Retrofit.
        buildConfigField("String", "API_BASE_URL", "\"https://myndpsicologia.onrender.com/\"")
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    buildTypes {
        release {
            optimization {
                enable = false
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)
    implementation(libs.work.runtime) // WorkManager: agenda o lembrete da sessão (R8)
    implementation(libs.room.runtime) // Room: cópia local das sessões para o modo offline (R5)
    annotationProcessor(libs.room.compiler)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}