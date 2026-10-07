package net.ploomsy.plums;

import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Consumable;
import io.papermc.paper.datacomponent.item.FoodProperties;
import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.util.Ticks;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.time.Duration;
import java.util.List;

/**
 * The Plum is a "fake" item: a plugin cannot register a new item, so this is an ordinary vanilla
 * item dressed up with data components. The client draws the plums:plum model (supplied by the
 * resource pack in paper/resourcepack) and the server recognises the stack by a tag in its
 * persistent data.
 */
public final class PlumItem {
  /** The vanilla item underneath. It decides vanilla behavior: PAPER does nothing, APPLE would be edible. */
  private static final Material BASE = Material.APPLE;

  /** plums:plum. Both the item-model id (assets/plums/items/plum.json in the pack) and the tag that marks a stack as ours. */
  private static final NamespacedKey ID = new NamespacedKey("plums", "plum");

  private PlumItem() {}

  public static ItemStack create(int amount) {
    ItemStack stack = ItemStack.of(BASE, amount);
    stack.setData(DataComponentTypes.ITEM_MODEL, ID);
    stack.setData(DataComponentTypes.ITEM_NAME, Component.text("Plum"));
    stack.setData(DataComponentTypes.CONSUMABLE, Consumable.consumable()
      .consumeSeconds(1.2f)
      .addEffects(List.of(
        ConsumeEffect.applyStatusEffects(
          List.of(new PotionEffect(PotionEffectType.RESISTANCE, secondsToTicks(5), 3, false),
            new PotionEffect(PotionEffectType.STRENGTH, secondsToTicks(4), 1, false)),
          0.67f),
        ConsumeEffect.applyStatusEffects(
          List.of(new PotionEffect(PotionEffectType.STRENGTH, secondsToTicks(5), 2, false),
            new PotionEffect(PotionEffectType.RESISTANCE, secondsToTicks(4), 1, false)),
          0.25f)
      ))
      .build()
    );
    stack.setData(DataComponentTypes.FOOD, FoodProperties.food().nutrition(4).saturation(7).canAlwaysEat(true).build());
    stack.editPersistentDataContainer(pdc -> pdc.set(ID, PersistentDataType.BOOLEAN, true));
    return stack;
  }

  public static boolean isPlum(ItemStack stack) {
    return stack.getPersistentDataContainer().has(ID, PersistentDataType.BOOLEAN);
  }

  private static int secondsToTicks(int seconds) {
    return seconds * Ticks.TICKS_PER_SECOND;
  }
}
