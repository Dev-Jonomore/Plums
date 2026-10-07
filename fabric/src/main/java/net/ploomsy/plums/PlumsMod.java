package net.ploomsy.plums;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PlumsMod implements ModInitializer {
  public static final String MOD_ID = PlumsCommon.MOD_ID;
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

  @Override
  public void onInitialize() {
    PlumsItems.initialize();
    PlumLoot.modifyTables();
    LOGGER.info("Plums loaded");
  }

  public static Identifier id(String path) {
    return Identifier.fromNamespaceAndPath(MOD_ID, path);
  }
}
