plugins {
    id("dev.isxander.modstitch.base") version "0.8.4"
    id("dev.isxander.modstitch.publishing") version "0.8.4"
}

fun prop(name: String, consumer: (prop: String) -> Unit) {
    (findProperty(name) as? String?)
        ?.let(consumer)
}

modstitch {
    prop("deps.minecraft") { minecraftVersion = it }

    parchment {
        prop("parchment.version") { mappingsVersion = it }
        prop("parchment.minecraft") { minecraftVersion = it }
    }

    metadata {
        modId = "durability_guard"
        modName = "Durability Guard"
        modVersion = "2.4.0+${stonecutter.current.project}"
        modDescription = "Stops you from mining if your tool has low durability."
        modLicense = "CC BY-NC-SA 4.0"
        modGroup = "dev.bigbrainrobin29"
        modAuthor = "BigBrainRobin29"

        replacementProperties.put("mod_modrinth", "https://modrinth.com/mod/durability-guard")
        replacementProperties.put("mod_sources", "https://github.com/BigBrainRobin29/DurabilityGuard")
        replacementProperties.put("mod_issues", "https://github.com/BigBrainRobin29/DurabilityGuard/issues")
        replacementProperties.put("minecraft", property("deps.minecraft.constraint") as String)
    }

    loom {
        fabricLoaderVersion = "0.18.5"
    }

    moddevgradle {
        prop("deps.neoforge") { neoForgeVersion = it }

        defaultRuns()

        configureNeoForge {
            runs.all {
                disableIdeRun()
            }
        }
    }

    mixin {
        addMixinsToModManifest = true

        configs.register("durability_guard")
    }
}

msPublishing {
    mpp {
        file = modstitch.finalJarTask.get().archiveFile
        displayName = "${modstitch.metadata.modName.get()} ${modstitch.metadata.modVersion.get()}"
        type = STABLE
        dryRun = true
        modLoaders.add(if (modstitch.isLoom) "fabric" else "neoforge")

        modrinth {
            accessToken = providers.gradleProperty("modrinth_token").orNull

            projectId = "mJB9S4Yq"
            changelog = rootProject.file("CHANGELOG.md").readText()
            projectDescription = rootProject.file("README.md").readText()

            minecraftVersionRange {
                prop("publish.minecraft_version.min") { start = it }
                prop("publish.minecraft_version.max") { end = it }
            }

            requires("fabric-api", "yacl")

            if (modstitch.isLoom) {
                optional("modmenu")
            }
        }
    }
}

stonecutter {
    var loader: String = name.split("-")[1]

    constants.match(
        loader,
        "fabric",
        "neoforge"
    )
}

dependencies {
    modstitch.loom {
        modstitchModImplementation("net.fabricmc.fabric-api:fabric-api:${property("deps.fabric_api")}")
        modstitchModCompileOnly("maven.modrinth:mOgUt4GM:${property("deps.modmenu")}")
    }

    if (stonecutter.eval(stonecutter.current.version, "<=1.20.3")) {
        modstitchModImplementation("maven.modrinth:1eAoo2KR:${property("deps.yacl")}")
    } else {
        modstitchModImplementation("dev.isxander:yet-another-config-lib:${property("deps.yacl")}")
    }
}

tasks.register<Copy>("buildAndCollect") {
    group = "build"
    from(modstitch.finalJarTask.map { it.archiveFile } )
    into(rootProject.layout.buildDirectory.dir("collected/${modstitch.metadata.modVersion.get().split("+")[0]}"))
    dependsOn("build")
}