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

// ./gradlew :core:compare compara regras e Naive Bayes. Só lê data/desenvolvimento.
tasks.register<JavaExec>("compare") {
    group = "verification"
    description = "Compara as duas abordagens no desenvolvimento (nunca no teste)."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.theguard.core.eval.CompareApproachesKt")
    args(rootProject.file("data").absolutePath)
    jvmArgs("-Dstdout.encoding=UTF-8")
}

// ./gradlew :core:finalEvaluation -Pconfirmar=sim é a execução única no conjunto de teste.
// Nenhuma outra tarefa (test, check, build) depende desta.
tasks.register<JavaExec>("finalEvaluation") {
    group = "verification"
    description = "Execução única no conjunto de teste. Só com -Pconfirmar=sim."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.theguard.core.eval.FinalEvaluationKt")
    args(
        rootProject.projectDir.absolutePath,
        providers.gradleProperty("confirmar").getOrElse(""),
    )
    jvmArgs("-Dstdout.encoding=UTF-8")
}

// ./gradlew :core:ruleReport mostra o efeito das regras. Só lê data/desenvolvimento.
tasks.register<JavaExec>("ruleReport") {
    group = "verification"
    description = "Efeito de cada regra nas mensagens de desenvolvimento (nunca no teste)."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("com.theguard.core.rules.RuleReportKt")
    args(rootProject.file("data").absolutePath)
    jvmArgs("-Dstdout.encoding=UTF-8")
}
