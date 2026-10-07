# Plums

One Gradle build, three loaders, one idea: a **Plum** item. The modules are independent; they
share the version catalog (`gradle/libs.versions.toml`), the group/version (`gradle.properties`)
and `common/` (see below). Minecraft 26.3, Java 25.

| Module | Target | The Plum is |
|---|---|---|
| `fabric/` | Fabric (Loom + Fabric API) | a real registered item, `plums:plum`, in the Ingredients creative tab |
| `neoforge/` | NeoForge (ModDevGradle) | the same, registered with a `DeferredRegister` |
| `paper/` | Paper plugin | a *fake* item: a vanilla stack carrying the `plums:plum` item model and a persistent-data tag. `/plum` gives you one |

## Commands

Use `./gradlew` (`gradlew.bat` on Windows).

| Task | Does |
|---|---|
| `build` | builds all three; jars land in `<module>/build/libs/` |
| `:fabric:runClient`, `:fabric:runServer` | dev game / server with the mod |
| `:fabric:genSources` | decompiles Minecraft once so the IDE can show its source |
| `:neoforge:runClient`, `:neoforge:runServer` | the same for NeoForge |
| `:paper:runServer` | dev Paper server with the plugin |

The first `runServer` stops at Mojang's EULA. Set `eula=true` in that module's `run/eula.txt`
yourself, then run it again.

## Shared code: `common/`

`common/` is not a Gradle project, just a folder that each module adds as a source directory, so
its code is compiled into every jar. It has no Minecraft, loader or Bukkit imports.

- `PlumsCommon.java`: the mod id, the item path, and **where Plums spawn**: `LOOT_CHANCES` maps a
  vanilla loot table path to the chance (0.0 to 1.0) that it also holds a Plum. Edit that one map
  and all three modules follow. Each module turns it into loot its own way: a `LootTableEvents`
  pool on Fabric (`PlumLoot`), a `LootTableLoadEvent` pool on NeoForge (`PlumLoot`), and
  `LootGenerateEvent` / `EntityDeathEvent` on Paper (`PlumsPlugin`).
- `src/main/resources/assets/plums/`: the item model, texture and lang file. The mods ship them
  in their jars; Paper ships them in the resource pack.

## How the item skeleton works

**Fabric and NeoForge** register a real item (`PlumsItems`) and add it to a vanilla creative tab.
Its look is data only, in `common/src/main/resources/assets/plums/`:
`items/plum.json` (which model) -> `models/item/plum.json` -> `textures/item/plum.png`,
and the name is in `lang/en_us.json`. The texture is a generated placeholder.

**Paper** cannot register items, so `PlumItem` dresses up a vanilla item (`Material.PAPER`) with
the `plums:plum` item model, a name, and a tag in its persistent data (`PlumItem.isPlum` reads
it back). The model comes from a resource pack: `./gradlew :paper:resourcePack` zips the shared
assets plus `paper/resourcepack/pack.mcmeta` into `paper/build/resourcepack/plums-pack.zip`
(without the pack players just see a renamed apple).

To add another item, repeat those pieces: the registration (or `PlumItem`-style factory) and the
three asset files, in `common/`.

### Requiring the resource pack (Paper)

Host `plums-pack.zip` somewhere with a direct download link, then in `server.properties`:

```properties
resource-pack=https://example.com/plums-pack.zip
resource-pack-sha1=<printed by :paper:resourcePack>
resource-pack-id=<any UUID; change it to make clients re-download>
require-resource-pack=true
resource-pack-prompt={"text":"Plums needs its resource pack."}
```

The zip is reproducible, so its SHA-1 only changes when the pack does. Players who decline are kicked.

## Notes

- Bumping Minecraft: change `minecraft` in `gradle/libs.versions.toml`, then each loader's line to
  the build that targets it. Also update `min_format`/`max_format` in
  `paper/resourcepack/pack.mcmeta` (97 is 26.3's resource pack format).
- Loot tables are the one place the three loaders do the same thing differently; a new Plum drop
  is a one-line change in `PlumsCommon.LOOT_CHANCES`. Only vanilla (`minecraft:`) tables are matched.
- Paper uses `paper-plugin.yml`, Paper's still-experimental manifest, on purpose.
- Metadata (`fabric.mod.json`, `paper-plugin.yml`, `neoforge.mods.toml`) takes the Minecraft and
  loader versions from the catalog at build time, so they cannot drift from the dependencies.
- Repositories are declared per module rather than centrally; see the comment in
  `settings.gradle.kts` for why.
