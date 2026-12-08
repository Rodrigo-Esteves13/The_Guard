plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// A base de dados (Firebase) precisa de `app/google-services.json`, que cada pessoa descarrega do
// seu projeto e que fica fora do repositório. Sem ele a app compila e funciona na mesma, e não
// pergunta nem envia nada.
if (file("google-services.json").exists()) {
    apply(plugin = libs.plugins.google.services.get().pluginId)
}

android {
    namespace = "com.theguard"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.theguard"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildTypes {
        // O APK a entregar. Sem a ferramenta de pré-visualização do Compose, que o APK de
        // depuração traz e que deixa outras apps abrir ecrãs de exemplo.
        // Assinado com a chave de depuração deste computador, que chega para instalar por APK.
        // Nunca pôr uma chave de assinatura no repositório.
        release {
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    buildFeatures {
        compose = true
    }

    // A língua escolhe-se dentro da app: as duas têm de vir sempre juntas.
    bundle {
        language {
            enableSplit = false
        }
    }
}

dependencies {
    implementation(project(":core"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.firestore)

    testImplementation(libs.junit)
}
