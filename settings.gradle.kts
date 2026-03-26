pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven { url = uri("https://maven.fabricmc.net/") }
        maven { url = uri("https://maven.modmuss50.me/") }
        maven("https://maven.kikugie.dev/snapshots")
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.9.1-beta.2"
}

stonecutter {
    create(rootProject) {
        versions("1.20", "1.20.3", "1.21", "1.21.2", "1.21.9")
        vcsVersion = "1.21.9"
    }
}

rootProject.name = "DurabilityGuard"