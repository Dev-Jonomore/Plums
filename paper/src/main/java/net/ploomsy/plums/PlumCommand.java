package net.ploomsy.plums;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.entity.Player;

/** /plum gives the executor a Plum. It stands in for the creative tab a real item would appear in. */
final class PlumCommand {
  private PlumCommand() {}

  static LiteralCommandNode<CommandSourceStack> create() {
    return Commands.literal("plum")
      .requires(source ->
        source.getSender().hasPermission("plums.give")
        && source.getSender() instanceof Player
      )
      .executes(ctx -> {
        Player player = (Player) ctx.getSource();
        player.getInventory().addItem(PlumItem.create(1)).values()
          .forEach(leftover -> player.getWorld().dropItem(player.getLocation(), leftover));
        return Command.SINGLE_SUCCESS;
      })
      .then(Commands.argument("amount", IntegerArgumentType.integer(1))
        .executes(ctx -> {
          Player player = (Player) ctx.getSource();
          player.getInventory().addItem(PlumItem.create(ctx.getArgument("amount", Integer.class))).values()
            .forEach(leftover -> player.getWorld().dropItem(player.getLocation(), leftover));
          return Command.SINGLE_SUCCESS;
        })
      )
      .build();
  }
}
