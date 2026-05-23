package com.arenasurvival.utils;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class RewardBuilder {

    /**
     * Builds the reward ItemStack from config section.
     * Supports placeholders: {date}, {players}, {winner}
     */
    public static ItemStack build(ConfigurationSection cfg, String winnerName, int playerCount) {
        if (cfg == null) return new ItemStack(Material.DIAMOND);

        // Material
        Material mat;
        try {
            mat = Material.valueOf(cfg.getString("material", "DIAMOND").toUpperCase());
        } catch (IllegalArgumentException e) {
            mat = Material.DIAMOND;
        }

        int amount = Math.max(1, Math.min(64, cfg.getInt("amount", 1)));
        ItemStack item = new ItemStack(mat, amount);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        // Display name
        String rawName = cfg.getString("name", "&6Recompensa da Arena");
        meta.setDisplayName(color(rawName));

        // Lore
        List<String> lore = cfg.getStringList("lore");
        if (!lore.isEmpty()) {
            List<String> colored = new ArrayList<>();
            String date = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date());
            for (String line : lore) {
                line = line
                    .replace("{date}", date)
                    .replace("{players}", String.valueOf(playerCount))
                    .replace("{winner}", winnerName);
                colored.add(color(line));
            }
            meta.setLore(colored);
        }

        // Unbreakable
        meta.setUnbreakable(cfg.getBoolean("unbreakable", false));

        // Item flags
        List<String> flags = cfg.getStringList("item-flags");
        for (String flagStr : flags) {
            try {
                meta.addItemFlags(ItemFlag.valueOf(flagStr.toUpperCase()));
            } catch (IllegalArgumentException ignored) {}
        }

        item.setItemMeta(meta);

        // Enchantments (after setting meta)
        List<String> enchants = cfg.getStringList("enchantments");
        for (String enchStr : enchants) {
            String[] parts = enchStr.split(":");
            if (parts.length != 2) continue;
            try {
                Enchantment ench = Enchantment.getByName(parts[0].toUpperCase());
                int level = Integer.parseInt(parts[1]);
                if (ench != null) {
                    item.addUnsafeEnchantment(ench, level);
                }
            } catch (Exception ignored) {}
        }

        return item;
    }

    public static String color(String s) {
        return ChatColor.translateAlternateColorCodes('&', s);
    }
}
