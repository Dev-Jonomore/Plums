package net.ploomsy.plums;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.world.LootGenerateEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.LocalDateTime;
import java.util.Random;

public final class PlumsPlugin extends JavaPlugin implements Listener {
  private static final Random RAND = new Random();

  @Override
  public void onEnable() {
    RAND.setSeed(LocalDateTime.now().hashCode());
    getServer().getPluginManager().registerEvents(this, this);
    getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event ->
        event.registrar().register(PlumCommand.create(), "Give yourself a Plum"));
  }

  @EventHandler
  public void onPoplarLeafBreak(BlockBreakEvent e) {
    Block block = e.getBlock();
    if (isPoplarLeaf(block) && RAND.nextDouble() < 0.4) {
      block.getDrops().add(PlumItem.create(RAND.nextInt(1, 2)));
    }
  }

  /** Containers: chests, barrels, and so on. */
  @EventHandler
  public void Loot(LootGenerateEvent e) {
    NamespacedKey table = e.getLootTable().getKey();
    if (rollsPlum(table.getNamespace(), table.getKey())) e.getLoot().add(PlumItem.create(1));
  }

  /** Mob drops. LootGenerateEvent never fires for these, so they are matched by entity type. */
  @EventHandler
  public void onDeath(EntityDeathEvent e) {
    if (rollsPlum("minecraft", "entities/" + e.getEntityType().getKey().getKey())) {
      e.getDrops().add(PlumItem.create(1));
    }
  }

  /** True with the chance PlumsCommon lists for this loot table (never, if it is not listed). */
  private boolean rollsPlum(String namespace, String path) {
    return RAND.nextFloat() < PlumsCommon.lootChance(namespace, path);
  }

  private boolean isPoplarLeaf(Block block) {
    return block.getType() == Material.ORANGE_POPLAR_LEAVES
      || block.getType() == Material.RED_POPLAR_LEAVES
      || block.getType() == Material.YELLOW_POPLAR_LEAVES;
  }
}
