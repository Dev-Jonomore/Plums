package net.ploomsy.plums;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class PlumsItems {
  private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(PlumsMod.MOD_ID);

  /** plums:plum. A plain item for now; registerItem(...) takes a factory when it needs its own Item subclass. */
  public static final DeferredItem<Item> PLUM = ITEMS.registerSimpleItem(
    PlumsCommon.PLUM,
    props -> props.component(
      DataComponents.CONSUMABLE,
      Consumable.builder()
        .consumeSeconds(1.2f)
        .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.RESISTANCE, TickUtil.fromSeconds(5), 3), 0.67f))
        .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.STRENGTH, TickUtil.fromSeconds(5), 2), 0.25f))
        .build()
    ).food(
      new FoodProperties.Builder()
        .nutrition(4)
        .saturationModifier(1f)
        .build()
    )
  );

  private PlumsItems() {}

  public static void register(IEventBus modEventBus) {
    ITEMS.register(modEventBus);
    modEventBus.addListener(PlumsItems::addToCreativeTabs);
  }

  private static void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
    if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
      event.accept(PLUM);
    }
  }
}
