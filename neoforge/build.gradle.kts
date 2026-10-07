plugins {
    `java-library`
    alias(libs.plugins.neoforge.moddev)
}

base {
    archivesName = "plums-neoforge"
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(libs.versions.java.get())
}

neoForge {
    version = libs.versions.neoforge.get()

    runs {
        register("client") {
            client()
        }
        register("server") {
            server()
            programArgument("--nogui")
        }
    }

    mods {
        // Tells the dev runs which sources belong to which mod.
        register("plums") {
            sourceSet(sourceSets.main.get())
        }
    }
}

// neoforge.mods.toml is a template (src/main/templates), so the Minecraft and NeoForge versions
// it declares always match the version catalog. The values are read here, at configuration
// time, so the task stays configuration-cache friendly.
val generateModMetadata = tasks.register<ProcessResources>("generateModMetadata") {
    val minecraft = libs.versions.minecraft.get()
    val metadata = mapOf(
        "mod_version" to project.version.toString(),
        "minecraft_version_range" to "[$minecraft]",
        "neo_version" to libs.versions.neoforge.get(),
    )
    inputs.properties(metadata)
    expand(metadata)
    from("src/main/templates")
    into(layout.buildDirectory.dir("generated/sources/modMetadata"))
}
// Ship the generated file, and regenerate it whenever the IDE syncs the project. Code and assets
// shared by all three modules live in ../common and are compiled into each jar.
sourceSets.main {
    java.srcDir("../common/src/main/java")
    resources.srcDir("../common/src/main/resources")
    resources.srcDir(generateModMetadata)
}
neoForge.ideSyncTask(generateModMetadata)
