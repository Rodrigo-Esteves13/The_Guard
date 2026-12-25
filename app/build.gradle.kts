import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Chave de assinatura própria: usada só se existir `keystore.properties` na raiz do repositório.
// O ficheiro e a chave ficam fora do Git (ver .gitignore). Com a mesma chave, uma versão nova
// instala-se por cima da antiga, mesmo que seja compilada noutro computador.
val keystoreSettings = rootProject.file("keystore.properties")
val ownKey = Properties().apply {
    if (keystoreSettings.exists()) keystoreSettings.inputStream().use { load(it) }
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
        // O número sobe em cada versão que se entrega, porque o Android recusa instalar um menor por
        // cima de um maior. O nome é o que a pessoa vê em "Sobre esta app" e na página de versões
        // do GitHub: a primeira publicada é a 0.1.0, e a 1.0.0 fica para a versão final.
        versionCode = 5
        versionName = "0.2.0"
    }

    signingConfigs {
        if (keystoreSettings.exists()) {
            create("own") {
                storeFile = rootProject.file(ownKey.getProperty("storeFile"))
                storePassword = ownKey.getProperty("storePassword")
                keyAlias = ownKey.getProperty("keyAlias")
                keyPassword = ownKey.getProperty("keyPassword")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildTypes {
        // O APK a entregar. Sem a ferramenta de pré-visualização do Compose, que o APK de
        // depuração traz e que deixa outras apps abrir ecrãs de exemplo.
        // Assinado com a chave própria, se houver; senão com a de depuração deste computador,
        // que chega para instalar por APK. Nunca pôr uma chave de assinatura no repositório.
        release {
            signingConfig =
                signingConfigs.getByName(if (keystoreSettings.exists()) "own" else "debug")
        }
    }

    buildFeatures {
        compose = true
    }

    // Os testes de ecrã (Robolectric) precisam dos recursos da app: textos, desenhos, tema.
    testOptions {
        unitTests.isIncludeAndroidResources = true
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
    // Só nos testes (nunca no APK): abrem os ecrãs na JVM, sem telemóvel. Ver docs/decisoes/0025.
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.compose.ui.test.junit4)
}
