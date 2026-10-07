package net.ploomsy.plums;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

import java.util.function.Function;

public final class PlumsItems {
  /** plums:plum. A plain item for now; swap Item::new for your own Item subclass to give it behavior. */
  public static final Item PLUM = register(
    PlumsCommon.PLUM,
    Item::new,
    new Item.Properties().food(
      new FoodProperties.Builder()
        .nutrition(4)
        .saturationModifier(1f)
        .build(),
      Consumable.builder()
        .consumeSeconds(1.2f)
        .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.RESISTANCE, TickUtil.fromSeconds(5), 3), 0.67f))
        .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.STRENGTH, TickUtil.fromSeconds(5), 2), 0.25f))
      .build()
    )
  );

  private PlumsItems() {}

  private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
    // An item has to know its own registry key before it is constructed.
    ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, PlumsMod.id(name));
    return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
  }

  /** Called from the mod initializer. Touching this class is also what runs the registrations above. */
  public static void initialize() {
    CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(tab -> tab.accept(PLUM));
  }
}
