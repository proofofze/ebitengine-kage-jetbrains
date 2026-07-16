plugins {
    kotlin("jvm") version "2.4.10"
    id("org.jetbrains.intellij.platform") version "2.5.0"
}

group = "com.github.zpeg"
version = "0.1.2"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        // Base IDE the sandbox runs and the plugin compiles against.
        // Swap for clion/goland/etc; Kage support is IDE-agnostic.
        intellijIdeaCommunity("2024.2.5")
    }
}

intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "242"
            untilBuild = provider { null }
        }
    }

    // Secrets come from the environment only — never commit them.
    // signPlugin / publishPlugin fail loudly if these are unset; buildPlugin is unaffected.
    signing {
        certificateChainFile = layout.projectDirectory.file(providers.environmentVariable("CERTIFICATE_CHAIN_FILE"))
        privateKeyFile = layout.projectDirectory.file(providers.environmentVariable("PRIVATE_KEY_FILE"))
        password = providers.environmentVariable("PRIVATE_KEY_PASSWORD")
    }

    publishing {
        token = providers.environmentVariable("JETBRAINS_PUBLISH_TOKEN")
    }
}

kotlin {
    jvmToolchain(21)
}
