package net.ploomsy.plums;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.LootTableLoadEvent;

/** Adds a Plum to the vanilla loot tables listed in PlumsCommon, each with its own chance. */
public final class PlumLoot {
  private PlumLoot() {}

  public static void register() {
    // Loot tables are a game event, so this goes on the main bus, not the mod bus.
    NeoForge.EVENT_BUS.addListener(PlumLoot::onLootTableLoad);
  }

  private static void onLootTableLoad(LootTableLoadEvent event) {
    Identifier id = event.getName();
    float chance = PlumsCommon.lootChance(id.getNamespace(), id.getPath());
    if (chance > 0f) {
      // A pool rolls once by default; the random-chance condition decides whether that roll yields a Plum.
      event.getTable().addPool(LootPool.lootPool()
        .name("plums_plum")
        .when(LootItemRandomChanceCondition.randomChance(chance))
        .add(LootItem.lootTableItem(PlumsItems.PLUM))
        .build());
    }
  }
}
