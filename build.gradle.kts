plugins {
    kotlin("jvm") version "1.9.22"
    id("org.jetbrains.compose") version "1.6.1"
}

group = "app.noxis"
version = "1.0.0"

dependencies {
    implementation(compose.desktop.currentOs)
    implementation("org.jetbrains.compose.material:material-desktop:1.6.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.17.0")
    implementation("net.sf.kxml:kxml2:2.3.0")
    implementation("uk.co.caprica:vlcj:4.8.3")
    // Фиксируем версии androidx, чтобы не обращаться к недоступному репозиторию JetBrains Space
    implementation("androidx.annotation:annotation:1.7.1")
    implementation("androidx.collection:collection:1.4.0")
    testImplementation(kotlin("test"))
    testImplementation("junit:junit:4.13.2")
}

// Приложение без Android SDK: общая логика лежит в исходниках core/.
sourceSets {
    main {
        kotlin.srcDirs("src/main/kotlin", "core/src/main/kotlin")
        resources.srcDirs("src/main/resources")
    }
    test {
        kotlin.srcDirs("src/test/kotlin", "core/src/test/kotlin")
    }
}

kotlin {
    jvmToolchain(17)
}

tasks.test { useJUnitPlatform() }

tasks.withType<JavaExec> {
    jvmArgs("--add-opens", "java.base/java.lang=ALL-UNNAMED")
}

compose.desktop {
    application {
        mainClass = "app.noxis.desktop.MainKt"
        nativeDistributions {
            targetFormats(org.jetbrains.compose.desktop.application.dsl.TargetFormat.Exe)
            packageName = "Noxis IPTV Desktop"
            packageVersion = "1.0.0"
            vendor = "Noxis"
            includeAllModules = true
        }
        buildTypes.release.proguard {
            isEnabled.set(false)
        }
    }
}
