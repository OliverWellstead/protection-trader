package com.oliverwellstead.protectiontrader;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.VillagerAcquireTradeEvent;

/**
 * Keeps the trader villager to the one trade from this plugin.
 */
public final class TraderListener implements Listener {

    private final ProtectionTraderPlugin plugin;

    public TraderListener(ProtectionTraderPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAcquireTrade(VillagerAcquireTradeEvent event) {
        if (plugin.traders().isTrader(event.getEntity())) {
            event.setCancelled(true);
        }
    }
}
