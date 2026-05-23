package com.arenasurvival.listeners;

import com.arenasurvival.ArenaPlugin;
import com.arenasurvival.arena.ArenaManager;
import com.arenasurvival.arena.ArenaState;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class ProtectionListener implements Listener {
    
    private final ArenaPlugin plugin;
    private final ArenaManager arena;
    
    public ProtectionListener(ArenaPlugin plugin) {
        this.plugin = plugin;
        this.arena = plugin.getArenaManager();
    }
    
    // Bloqueia PvP fora do estado RUNNING
    @EventHandler
    public void onPvP(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        if (!(event.getDamager() instanceof Player)) return;
        
        Player victim = (Player) event.getEntity();
        Player attacker = (Player) event.getDamager();
        
        boolean victimInArena = arena.isInArena(victim.getUniqueId());
        boolean attackerInArena = arena.isInArena(attacker.getUniqueId());
        
        if (!victimInArena && !attackerInArena) return;
        
        // Bloqueia se não estiver em RUNNING
        if (arena.getState() != ArenaState.RUNNING) {
            event.setCancelled(true);
            attacker.sendMessage("\u00a7cPvP só durante a batalha!");
        }
        
        // Bloqueia ataque a espectadores
        if (arena.isSpectator(victim.getUniqueId()) || arena.isSpectator(attacker.getUniqueId())) {
            event.setCancelled(true);
        }
    }
    
    // Bloqueia comandos configurados durante a batalha
    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player p = event.getPlayer();
        if (!arena.isInArena(p.getUniqueId())) return;
        if (arena.getState() != ArenaState.RUNNING) return;
        
        if (!plugin.getConfig().getBoolean("protections.block-commands-in-battle", true)) return;
        
        String cmd = event.getMessage().split(" ")[0].substring(1).toLowerCase();
        List<String> blocked = plugin.getConfig().getStringList("protections.blocked-commands");
        
        if (blocked.contains(cmd)) {
            event.setCancelled(true);
            p.sendMessage("\u00a7c\u00a7l✖ \u00a7cComando bloqueado durante a batalha!");
        }
    }
    
    // Checa itens proibidos (chamado pelo ArenaManager.joinArena)
    public boolean hasForbiddenItems(Player p) {
        if (!plugin.getConfig().getBoolean("protections.check-forbidden-items", false)) {
            return false;
        }
        
        List<String> forbidden = plugin.getConfig().getStringList("protections.forbidden-items");
        
        for (ItemStack item : p.getInventory().getContents()) {
            if (item == null || item.getType() == Material.AIR) continue;
            if (forbidden.contains(item.getType().name())) {
                return true;
            }
        }
        
        for (ItemStack item : p.getInventory().getArmorContents()) {
            if (item == null || item.getType() == Material.AIR) continue;
            if (forbidden.contains(item.getType().name())) {
                return true;
            }
        }
        
        return false;
    }
}
