import org.jetbrains.kotlin.gradle.dsl.JvmDefaultMode
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("java")
    // Must match the Kotlin bundled with the target platform (2026.3 ships Kotlin 2.4).
    id("org.jetbrains.kotlin.jvm") version "2.4.10"
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "io.github.anto"
version = "1.2.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

// Prefer a locally installed PyCharm (no download); otherwise download it once.
val localIde = listOf(
    "${System.getProperty("user.home")}/Applications/PyCharm.app",
    "/Applications/PyCharm.app",
).map(::file).firstOrNull { it.exists() }

dependencies {
    intellijPlatform {
        if (localIde != null) {
            local(localIde)
        } else {
            create("PY", "2026.3")
        }
        // Since 2026.2 JCEF is a bundled plugin rather than part of the platform core.
        bundledPlugin("com.intellij.modules.jcef")
    }
}

intellijPlatform {
    buildSearchableOptions = false
    instrumentCode = false
    pluginConfiguration {
        id = "io.github.anto.pokemon-jetbrains"
        name = "Pokemon"
        version = project.version.toString()
        ideaVersion {
            // 2026.3. Older IDEs can keep using plugin version 1.1.x.
            sinceBuild = "263"
            untilBuild = provider { null }
        }
    }
    // `./gradlew verifyPlugin` checks binary compatibility with the IDE we build against.
    pluginVerification {
        ides {
            if (localIde != null) local(localIde) else create("PY", "2026.3")
        }
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_25
        // Don't emit DefaultImpls bridge stubs for inherited interface defaults. Those stubs
        // override every ToolWindowFactory default (isApplicable, getAnchor, manage, ...) and
        // make the Plugin Verifier report deprecated/experimental API usages we never wrote.
        jvmDefault = JvmDefaultMode.NO_COMPATIBILITY
    }
}
