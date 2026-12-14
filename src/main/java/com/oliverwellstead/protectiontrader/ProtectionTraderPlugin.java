package com.oliverwellstead.protectiontrader;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main class of the Protection Trader plugin.
 */
public final class ProtectionTraderPlugin extends JavaPlugin {

    private TraderService traderService;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.traderService = new TraderService(this);

        getServer().getPluginManager().registerEvents(new TraderListener(this), this);

        PluginCommand command = getCommand("protvillager");
        if (command != null) {
            TraderCommand executor = new TraderCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        } else {
            getLogger().severe("Command 'protvillager' is missing from plugin.yml.");
        }
    }

    /**
     * Reads the config again.
     */
    public void reloadSettings() {
        reloadConfig();
    }

    public TraderService traders() {
        return traderService;
    }
}
