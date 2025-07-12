import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.2.0"
    alias(libs.plugins.indra) apply false
    alias(libs.plugins.indraGit)
    alias(libs.plugins.shadow)
    alias(libs.plugins.spotless)
    alias(libs.plugins.ksp)
    id("xyz.jpenilla.run-paper") version "2.3.1"
}

group = "com.earthpol"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/") {
        name = "papermc-repo"
    }
    maven("https://oss.sonatype.org/content/groups/public/") {
        name = "sonatype"
    }
    maven("https://repo.aikar.co/content/groups/aikar/") {
        name = "aikar-repo"
    }
    maven("https://jitpack.io") {
        name = "jitpack"
        content { includeGroupByRegex("com\\.github\\..*") }
    }
}

dependencies {
    implementation(platform(kotlin("bom")))

    implementation("io.insert-koin", "koin-core", "4.1.0")
    api("io.insert-koin", "koin-annotations", "2.1.0")
    ksp("io.insert-koin", "koin-ksp-compiler", "2.1.0")

    compileOnly("dev.folia", "folia-api", "1.21.5-R0.1-SNAPSHOT")
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
    implementation("co.aikar:acf-paper:0.5.1-SNAPSHOT")
    implementation("com.github.Anon8281:UniversalScheduler:0.1.7")
}

tasks {

    shadowJar {
        mergeServiceFiles()
        archiveClassifier.set(null as String?)
        archiveBaseName.set(project.name) // Use uppercase name for final jar

        val prefix = "${project.group}.${project.name.lowercase()}.lib"
        sequenceOf(
            "org.koin",
            "kotlin",
            "io.papermc"
        ).forEach { pkg ->
            relocate(pkg, "$prefix.$pkg")
        }

        dependencies {
            exclude(dependency("org.jetbrains:annotations"))
            exclude(dependency("io.insert-koin:koin-annotations"))
        }
    }

    runPaper.folia.registerTask()

    runServer {
        // Configure the Minecraft version for our task.
        // This is the only required configuration besides applying the plugin.
        // Your plugin's jar (or shadowJar if present) will be used automatically.
        minecraftVersion("1.21.5")
    }
    spotless {
        val overrides = mapOf(
            "ktlint_standard_filename" to "disabled",
            "ktlint_standard_trailing-comma-on-call-site" to "disabled",
            "ktlint_standard_trailing-comma-on-declaration-site" to "disabled",
        )

        kotlin {
            targetExclude("build/**")

            ktlint(libs.versions.ktlint.get()).editorConfigOverride(overrides)
        }
        kotlinGradle {
            ktlint(libs.versions.ktlint.get()).editorConfigOverride(overrides)
        }
    }
}

kotlin {
    jvmToolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
    compilerOptions {
        jvmTarget = JvmTarget.JVM_21
        freeCompilerArgs = listOf("-Xjdk-release=21")
    }
}

tasks.build {
    dependsOn("shadowJar")
}

tasks.processResources {
    val props = mapOf("version" to version)
    inputs.properties(props)
    filteringCharset = "UTF-8"
    filesMatching("plugin.yml") {
        expand(props)
    }
}
