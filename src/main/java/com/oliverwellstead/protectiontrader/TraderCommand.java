package com.oliverwellstead.protectiontrader;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Handles /protvillager spawn, remove, status and reload.
 */
public final class TraderCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("spawn", "remove", "status", "reload");
    private static final String PREFIX = "[Protection Trader] ";

    private final ProtectionTraderPlugin plugin;

    public TraderCommand(ProtectionTraderPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            ((Audience) sender).sendMessage(Component.text("This command can only be used by a player."));
            return true;
        }

        if (args.length == 0) {
            sendUsage(player, label);
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "spawn" -> spawn(player);
            case "remove" -> remove(player);
            case "status" -> status(player);
            case "reload" -> reload(player);
            default -> sendUsage(player, label);
        }
        return true;
    }

    private void spawn(Player player) {
        if (!requireCreative(player)) {
            return;
        }
        Location location = player.getLocation();
        Villager villager = plugin.traders().spawnTrader(location);
        send(player, Component.text(PREFIX + "Trader spawned at "
                + location.getBlockX() + ", " + location.getBlockY() + ", " + location.getBlockZ() + ".",
                NamedTextColor.GREEN));
        plugin.getLogger().info(player.getName() + " spawned a trader at "
                + location.getBlockX() + ", " + location.getBlockY() + ", " + location.getBlockZ()
                + " in world " + location.getWorld().getName() + " (entity " + villager.getUniqueId() + ").");
    }

    private void remove(Player player) {
        if (!requireCreative(player)) {
            return;
        }
        double radius = Math.max(1.0D, plugin.getConfig().getDouble("remove-radius", 10.0D));
        int removed = plugin.traders().removeTradersNear(player, radius);
        if (removed == 0) {
            send(player, Component.text(PREFIX + "No trader found within "
                    + (int) radius + " blocks.", NamedTextColor.YELLOW));
            return;
        }
        send(player, Component.text(PREFIX + "Removed " + removed + " trader(s).", NamedTextColor.GREEN));
        plugin.getLogger().info(player.getName() + " removed " + removed + " trader(s).");
    }

    private void status(Player player) {
        send(player, Component.text(PREFIX + "Version: " + plugin.getPluginMeta().getVersion(),
                NamedTextColor.GRAY));

        double radius = Math.max(1.0D, plugin.getConfig().getDouble("remove-radius", 10.0D));
        Optional<Villager> nearest = plugin.traders().findTraderNear(player, radius);
        send(player, Component.text(PREFIX + "Nearest trader: "
                + (nearest.isPresent() ? "yes" : "none") + " within " + (int) radius + " blocks.",
                NamedTextColor.GRAY));
    }

    private void reload(Player player) {
        if (!player.hasPermission("protectiontrader.reload")) {
            send(player, Component.text(PREFIX + "You do not have permission to reload.", NamedTextColor.RED));
            return;
        }
        plugin.reloadSettings();
        send(player, Component.text(PREFIX + "Config reloaded.", NamedTextColor.GREEN));
    }

    private boolean requireCreative(Player player) {
        if (player.getGameMode() == GameMode.CREATIVE) {
            return true;
        }
        send(player, Component.text(PREFIX + "You must be in creative mode to spawn or remove the trader.",
                NamedTextColor.RED));
        return false;
    }

    private void sendUsage(Player player, String label) {
        send(player, Component.text(PREFIX + "Usage: /" + label + " <spawn|remove|status|reload>",
                NamedTextColor.GRAY));
    }

    private void send(Player player, Component message) {
        ((Audience) player).sendMessage(message);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }
        String start = args[0].toLowerCase(Locale.ROOT);
        return SUBCOMMANDS.stream().filter(name -> name.startsWith(start)).toList();
    }
}
