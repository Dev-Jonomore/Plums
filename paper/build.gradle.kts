import java.security.MessageDigest

plugins {
    `java-library`
    alias(libs.plugins.run.paper)
}

base {
    archivesName = "plums-paper"
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly(libs.paper.api)
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(libs.versions.java.get())
}

// Shared code only. The shared assets are not for the plugin jar: they ship in the resource pack.
sourceSets.main {
    java.srcDir("../common/src/main/java")
}

tasks {
    // ./gradlew :paper:resourcePack builds the pack players download: the shared assets plus
    // resourcepack/pack.mcmeta. Host the zip and point the server at it (README, "Requiring the
    // resource pack"). The SHA-1 is printed because server.properties needs it, and the zip is
    // reproducible so that hash only changes when the pack does.
    register<Zip>("resourcePack") {
        archiveFileName = "plums-pack.zip"
        destinationDirectory = layout.buildDirectory.dir("resourcepack")
        isPreserveFileTimestamps = false
        isReproducibleFileOrder = true
        from("resourcepack")
        from("../common/src/main/resources") { include("assets/**") }
        val pack = archiveFile
        doLast {
            val sha1 = MessageDigest.getInstance("SHA-1")
                .digest(pack.get().asFile.readBytes()).joinToString("") { "%02x".format(it) }
            logger.lifecycle("${pack.get().asFile}\nresource-pack-sha1=$sha1")
        }
    }

    processResources {
        // Read here, at configuration time, rather than inside filesMatching: that block runs
        // during execution, where touching `project` is Task.project and defeats the
        // configuration cache.
        val metadata = mapOf(
            "version" to project.version.toString(),
            "minecraft_version" to libs.versions.minecraft.get(),
        )
        inputs.properties(metadata)
        filesMatching("paper-plugin.yml") { expand(metadata) }
    }

    // ./gradlew :paper:runServer starts a dev server with this plugin loaded.
    runServer {
        minecraftVersion(libs.versions.minecraft.get())
    }
}
