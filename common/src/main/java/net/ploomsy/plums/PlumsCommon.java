package net.ploomsy.plums;

import java.util.Map;

/**
 * Everything the three modules agree on, with no Minecraft, loader or Bukkit imports so that
 * each of them can compile it. Each module adds common/src/main/java as a source directory.
 */
public final class PlumsCommon {
  public static final String MOD_ID = "plums";

  /** Path of the plum item: plums:plum. */
  public static final String PLUM = "plum";

  /**
   * Built-in loot tables that may also hold a Plum, by path in the minecraft namespace, mapped to the
   * chance (0.0 to 1.0) that one is added. Modules turn these strings into their own key types.
   */
  private static final Map<String, Float> LOOT_CHANCES = Map.ofEntries(
    Map.entry("barrels/abandoned_camp_barrel", 0.75f),
    Map.entry("chests/abandoned_camp_common_chest", 0.75f),
    Map.entry("chests/abandoned_camp_secret_chest", 0.35f),
    Map.entry("chests/abandoned_mineshaft", 0.65f),
    Map.entry("chests/village/village_plains_house", 0.75f),
    Map.entry("chests/village/village_savanna_house", 0.75f),
    Map.entry("chests/village/village_snowy_house", 0.75f),
    Map.entry("chests/village/village_taiga_house", 0.75f),
    Map.entry("chests/shipwreck_supply", 0.65f),
    Map.entry("chests/jungle_temple", 0.45f),
    Map.entry("chests/pillager_outpost", 0.5f),
    Map.entry("entities/witch", 0.15f),
    Map.entry("entities/fox", 0.10f)
  );

  private PlumsCommon() {}

  /** The chance that this loot table also drops a Plum; 0 for any table that is not listed or not vanilla's. */
  public static float lootChance(String namespace, String path) {
    return namespace.equals("minecraft") ? LOOT_CHANCES.getOrDefault(path, 0f) : 0f;
  }
}
