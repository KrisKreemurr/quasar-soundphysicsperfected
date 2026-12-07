// Quasar fork: NeoForge 26.3 only, built with ModDevGradle (same setup as quasar-mc).
// Upstream's Stonecutter/Architectury Loom multi-loader build was removed on this branch.
pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://maven.neoforged.net/releases")
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "SoundPhysicsPerfected"
