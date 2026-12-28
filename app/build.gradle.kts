plugins {
    alias(libs.plugins.android.application)
    // Add the Google services Gradle plugin
    id("com.google.gms.google-services")

}

android {
    namespace = "com.example.marca_tento"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.marca_tento"
        minSdk = 33
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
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

    implementation(libs.appcompat)
    implementation(libs.material)

    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)

    // Firebase BoM
    implementation(platform("com.google.firebase:firebase-bom:35.3.0"))

    // Firebase Authentication (login anônimo)
    implementation("com.google.firebase:firebase-auth")

    // Firebase Cloud Firestore (banco de dados)
    implementation("com.google.firebase:firebase-firestore")

    // Firebase Analytics (opcional, mantém o que já existia)
    implementation("com.google.firebase:firebase-analytics")
}
