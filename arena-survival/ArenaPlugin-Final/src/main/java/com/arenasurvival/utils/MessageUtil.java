package com.arenasurvival.utils;

import com.arenasurvival.ArenaPlugin;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class MessageUtil {

    private static String prefix() {
        return color(ArenaPlugin.getInstance().getConfig().getString("messages.prefix", "&8[&cArena&8] &r"));
    }

    public static String get(String key, String... replacements) {
        String msg = ArenaPlugin.getInstance().getConfig().getString("messages." + key, key);
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            msg = msg.replace(replacements[i], replacements[i + 1]);
        }
        return color(prefix() + msg);
    }

    public static void send(Player p, String key, String... replacements) {
        p.sendMessage(get(key, replacements));
    }

    public static void broadcast(String key, String... replacements) {
        Bukkit.broadcastMessage(get(key, replacements));
    }

    public static String color(String s) {
        return ChatColor.translateAlternateColorCodes('&', s);
    }

    public static String formatTime(long seconds) {
        if (seconds <= 0) return "0s";
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;
        StringBuilder sb = new StringBuilder();
        if (h > 0) sb.append(h).append("h ");
        if (m > 0) sb.append(m).append("m ");
        if (s > 0 || sb.length() == 0) sb.append(s).append("s");
        return sb.toString().trim();
    }
}
