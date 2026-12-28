pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.fabricmc.net/") { name = "FabricMC" }
        maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
        maven("https://repo.spongepowered.org/repository/maven-public/") { name = "Sponge" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10"
    // Downloads missing JDKs for the toolchains (17 / 21)
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        // Every branch is a folder with its own `src/` and `build.gradle.kts`.
        // `common` needs every version that is used by at least one loader.
        branch("common") { versions("1.20.1", "1.21.1", "1.21.4") }
        branch("fabric") { versions("1.20.1", "1.21.1", "1.21.4") }
        // The `legacyforge` plugin stops at 1.20.1, newer versions need another loader branch (e.g. NeoForge)
        branch("forge") { versions("1.20.1") }

        vcsVersion = "1.20.1"
    }
}

rootProject.name = "death-locator"
