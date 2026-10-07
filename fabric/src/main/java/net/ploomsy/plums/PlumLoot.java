package net.ploomsy.plums;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

/** Adds a Plum to the vanilla loot tables listed in PlumsCommon, each with its own chance. */
public final class PlumLoot {
  private PlumLoot() {}

  public static void modifyTables() {
    LootTableEvents.MODIFY.register((key, tableBuilder, source, _) -> {
      if (!source.isBuiltin()) return;
      float chance = PlumsCommon.lootChance(key.identifier().getNamespace(), key.identifier().getPath());
      if (chance > 0f) {
        // A pool rolls once by default; the random-chance condition decides whether that roll yields a Plum.
        tableBuilder.withPool(LootPool.lootPool()
          .when(LootItemRandomChanceCondition.randomChance(chance))
          .add(LootItem.lootTableItem(PlumsItems.PLUM)));
      }
    });
  }
}
