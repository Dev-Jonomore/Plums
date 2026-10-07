package net.ploomsy.plums;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

// The value must match modId in META-INF/neoforge.mods.toml.
@Mod(PlumsMod.MOD_ID)
public class PlumsMod {
  public static final String MOD_ID = PlumsCommon.MOD_ID;
  public static final Logger LOGGER = LogUtils.getLogger();

  // FML passes the mod event bus in by parameter type.
  public PlumsMod(IEventBus modEventBus) {
    PlumsItems.register(modEventBus);
    PlumLoot.register();
    LOGGER.info("Plums loaded");
  }
}
