plugins {
    alias(libs.plugins.fabric.loom)
}

base {
    archivesName = "plums-fabric"
}

// Minecraft 26.x ships unobfuscated, so Loom has no mappings and no remapping step to
// configure: the mod compiles straight against Mojang's names, and everything below is a
// plain `implementation` (no modImplementation).
dependencies {
    minecraft(libs.minecraft)
    implementation(libs.fabric.loader)
    implementation(libs.fabric.api)
}

loom {
    // There is no client-only code. If it ever appears, call splitEnvironmentSourceSets() here,
    // put it in src/client (also listed under the mod below), and add a "client" entrypoint to
    // fabric.mod.json, so the dedicated server can never load it by accident.
    mods {
        register("plums") {
            sourceSet(sourceSets.main.get())
        }
    }
}

// Code and assets shared by all three modules live in ../common and are compiled into each jar.
sourceSets.main {
    java.srcDir("../common/src/main/java")
    resources.srcDir("../common/src/main/resources")
}

val javaVersion = libs.versions.java.get()

java {
    toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
    withSourcesJar()
}

tasks.processResources {
    // Read here, at configuration time, rather than inside filesMatching: that block runs
    // during execution, where touching `project` is Task.project and defeats the
    // configuration cache.
    val metadata = mapOf(
        "version" to project.version.toString(),
        "minecraft_version" to libs.versions.minecraft.get(),
        "loader_version" to libs.versions.fabric.loader.get(),
        "java_version" to javaVersion,
    )
    inputs.properties(metadata)
    filesMatching("fabric.mod.json") { expand(metadata) }
}
