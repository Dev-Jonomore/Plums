// One repo, three loader modules: fabric, paper, neoforge. They share a version catalog
// (gradle/libs.versions.toml), a group/version (gradle.properties) and the plain folder
// common/ (code and assets each module adds as a source directory; it is not a Gradle
// project), so each one can still be built, run and released on its own.

pluginManagement {
    repositories {
        // Fabric Loom is published to Fabric's own maven, not the plugin portal.
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        gradlePluginPortal()
        mavenCentral()
    }
}

// Repositories are declared per module, not centrally with FAIL_ON_PROJECT_REPOS (Gradle's usual
// advice). Loom adds its own project-level repositories and that mode aborts the build: tried
// with Loom 1.18.2, "repository 'LoomLocalRemappedMods' was added by plugin class ...".
// Loom and ModDevGradle both ship opt-in settings plugins to centralise theirs
// (net.fabricmc.fabric-loom-repositories, net.neoforged.moddev.repositories), but those need
// their versions repeated in this file, which is not worth it for the one repository paper uses.

rootProject.name = "Plums"

include("fabric")
include("paper")
include("neoforge")
