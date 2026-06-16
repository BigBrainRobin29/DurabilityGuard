plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter.active("26.2-fabric")

stonecutter.tasks {
    order("publishModrinth")
}

stonecutter.parameters {
    replacements.string {
        direction = eval(current.version, ">=1.20.3")
        replace("SystemToastIds", "SystemToastId")
    }

    replacements.string {
        direction = eval(current.version, ">=1.21.11")
        replace("ResourceLocation", "Identifier")
    }

    replacements.string {
        direction = eval(current.version, ">=26.1")
        replace("KeyBindingHelper", "KeyMappingHelper")
        replace("registerKeyBinding", "registerKeyMapping")
        replace("keybinding", "keymapping")
    }
}

allprojects {
    repositories {
        mavenCentral()
        mavenLocal()
        maven("https://maven.neoforged.net/releases")
        maven("https://maven.fabricmc.net/")
        maven("https://maven.parchmentmc.org/")
        maven("https://maven.isxander.dev/releases/")
        maven("https://api.modrinth.com/maven/")
        maven("https://thedarkcolour.github.io/KotlinForForge/")
        maven("https://libraries.minecraft.net")
    }
}