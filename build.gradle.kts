import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `maven-publish`

    kotlin("jvm") version "2.2.0"
    alias(libs.plugins.shadow)
    alias(libs.plugins.ksp)
    id("io.gitlab.arturbosch.detekt") version "1.23.8"
    id("xyz.jpenilla.run-paper") version "2.3.1"
}

group = "com.earthpol"
version = "0.1.0"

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
}

dependencies {
    implementation(platform(kotlin("bom")))

    implementation("io.insert-koin", "koin-core", "4.1.0")
    api("io.insert-koin", "koin-annotations", "2.1.0")
    ksp("io.insert-koin", "koin-ksp-compiler", "2.1.0")

    detektPlugins("io.gitlab.arturbosch.detekt:detekt-formatting:1.23.8")
    detekt("io.gitlab.arturbosch.detekt:detekt-cli:1.23.8")

    compileOnly("dev.folia", "folia-api", "1.21.5-R0.1-SNAPSHOT")
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
    implementation("co.aikar:acf-paper:0.5.1-SNAPSHOT")

    implementation("com.cjcrafter:foliascheduler:0.7.2")
}

tasks {
    shadowJar {
        mergeServiceFiles()
        archiveClassifier.set(null as String?)
        archiveBaseName.set(project.name) // Use uppercase name for final jar

        manifest {
            attributes["paperweight-mappings-namespace"] = "mojang"
        }

        val prefix = "${project.group}.${project.name.lowercase()}.lib"
        sequenceOf(
            "org.koin",
            "kotlin",
            "dev.folia",
            "co.aikar",
            "com.cjcrafter.foliascheduler"
        ).forEach { pkg ->
            relocate(pkg, "$prefix.$pkg")
        }

        dependencies {
            exclude(dependency("org.jetbrains:annotations"))
            exclude(dependency("io.insert-koin:koin-annotations"))
            exclude(dependency("io.gitlab.arturbosch.detekt:detekt-cli"))
        }
    }

    runPaper.folia.registerTask()

    runServer {
        // Configure the Minecraft version for our task.
        // This is the only required configuration besides applying the plugin.
        // Your plugin's jar (or shadowJar if present) will be used automatically.
        minecraftVersion("1.21.5")
    }
}

detekt {
    toolVersion = " 1.23.8"
    config.setFrom(file("detekt.yml"))
    buildUponDefaultConfig = true
    autoCorrect = true
    ignoreFailures = true
}

kotlin {
    jvmToolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
    compilerOptions {
        jvmTarget = JvmTarget.JVM_21
        freeCompilerArgs = listOf("-Xjdk-release=21")
        javaParameters = true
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

publishing {
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/EarthPol/Terrorism")
            credentials {
                username = project.findProperty("gpr.user") as String? ?: System.getenv("GITHUB_ACTOR")
                password = project.findProperty("gpr.key") as String? ?: System.getenv("GITHUB_TOKEN")
            }
        }
    }

    publications {
        register<MavenPublication>("gpr") {
            from(components["java"])
        }
    }
}