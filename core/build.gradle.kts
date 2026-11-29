import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Módulo em Kotlin puro: não depende de Android, por isso testa-se sem telemóvel.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    testImplementation(libs.junit)
}

// ./gradlew :core:validateData verifica os ficheiros da pasta data/ do repositório.
tasks.register<JavaExec>("validateData") {
    group = "verification"
    description = "Valida os ficheiros de mensagens da pasta data/."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.theguard.core.data.ValidateDataKt")
    args(rootProject.file("data").absolutePath)
    // Sem isto, os acentos aparecem trocados na consola do Windows.
    jvmArgs("-Dstdout.encoding=UTF-8")
}
