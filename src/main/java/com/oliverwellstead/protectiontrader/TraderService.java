package com.oliverwellstead.protectiontrader;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Builds, finds and removes the trader villager.
 */
public final class TraderService {

    private final ProtectionTraderPlugin plugin;
    private final NamespacedKey traderKey;

    public TraderService(ProtectionTraderPlugin plugin) {
        this.plugin = plugin;
        this.traderKey = new NamespacedKey(plugin, "trader");
    }

    /**
     * Builds the book that the villager sells.
     */
    public ItemStack createBook() {
        int level = Math.max(1, plugin.getConfig().getInt("trade.book-level", 6));
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = book.getItemMeta();
        // An enchanted book keeps its enchantment in the stored list. A normal
        // enchantment on a book item does nothing when a player uses the book.
        if (meta instanceof EnchantmentStorageMeta storage) {
            storage.addStoredEnchant(Enchantment.PROTECTION, level, true);
        } else {
            meta.addEnchant(Enchantment.PROTECTION, level, true);
        }
        book.setItemMeta(meta);
        return book;
    }

    /**
     * Builds the single trade: full stacks of diamonds for one book.
     */
    public MerchantRecipe createRecipe() {
        int stacks = Math.max(1, plugin.getConfig().getInt("trade.diamond-stacks", 2));
        int maxUses = Math.max(1, plugin.getConfig().getInt("trade.max-uses", 100000));

        MerchantRecipe recipe = new MerchantRecipe(createBook(), maxUses);
        for (int i = 0; i < stacks; i++) {
            recipe.addIngredient(new ItemStack(Material.DIAMOND, 64));
        }
        recipe.setExperienceReward(false);
        recipe.setPriceMultiplier(0.0F);
        recipe.setIgnoreDiscounts(true);
        return recipe;
    }

    /**
     * Spawns one trader villager at the given location.
     */
    public Villager spawnTrader(Location location) {
        Villager villager = location.getWorld().spawn(location, Villager.class);
        villager.setPersistent(true);
        villager.setProfession(Villager.Profession.LIBRARIAN);
        villager.setVillagerType(Villager.Type.PLAINS);
        villager.setVillagerLevel(5);
        villager.setRecipes(List.of(createRecipe()));
        villager.customName(Component.text("Protection Trader", NamedTextColor.LIGHT_PURPLE));
        villager.setCustomNameVisible(true);
        villager.getPersistentDataContainer().set(traderKey, PersistentDataType.BYTE, (byte) 1);
        return villager;
    }

    /**
     * True when the entity is a villager made by this plugin.
     */
    public boolean isTrader(Entity entity) {
        return entity instanceof Villager villager
                && villager.getPersistentDataContainer().has(traderKey, PersistentDataType.BYTE);
    }

    /**
     * Finds the trader closest to the player inside the radius.
     */
    public Optional<Villager> findTraderNear(Player player, double radius) {
        List<Villager> traders = new ArrayList<>();
        for (Entity entity : player.getWorld().getNearbyEntities(player.getLocation(), radius, radius, radius)) {
            if (isTrader(entity)) {
                traders.add((Villager) entity);
            }
        }
        if (traders.isEmpty()) {
            return Optional.empty();
        }
        Location center = player.getLocation();
        traders.sort(Comparator.comparingDouble(trader -> trader.getLocation().distanceSquared(center)));
        return Optional.of(traders.get(0));
    }

    /**
     * Removes every trader villager in the radius. Returns how many were removed.
     */
    public int removeTradersNear(Player player, double radius) {
        List<Entity> found = new ArrayList<>();
        for (Entity entity : player.getWorld().getNearbyEntities(player.getLocation(), radius, radius, radius)) {
            if (isTrader(entity)) {
                found.add(entity);
            }
        }
        found.forEach(Entity::remove);
        return found.size();
    }
}
