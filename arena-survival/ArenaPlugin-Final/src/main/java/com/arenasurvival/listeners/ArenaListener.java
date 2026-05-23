package com.arenasurvival.listeners;

import com.arenasurvival.ArenaPlugin;
import com.arenasurvival.arena.ArenaManager;
import com.arenasurvival.arena.ArenaState;
import com.arenasurvival.utils.MessageUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

import java.util.UUID;

public class ArenaListener implements Listener {

    private final ArenaPlugin plugin;
    private final ArenaManager arena;

    public ArenaListener(ArenaPlugin plugin) {
        this.plugin = plugin;
        this.arena = plugin.getArenaManager();
    }

    // ── Player death inside arena ──
    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player dead = event.getEntity();
        UUID uid = dead.getUniqueId();

        if (!arena.isInArena(uid)) return;
        if (arena.getState() != ArenaState.RUNNING) return;

        // Prevent item drops - player keeps their items and gets them back on return
        event.setDroppedExp(0);
        event.getDrops().clear();
        event.setDeathMessage(null);
        event.setKeepInventory(true);

        // Find killer
        Player killer = null;
        if (dead.getKiller() != null) {
            killer = dead.getKiller();
        }

        arena.eliminatePlayer(dead, killer);
    }

    // ── Respawn inside arena (go to spectator spawn) ──
    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player p = event.getPlayer();
        if (!arena.isInArena(p.getUniqueId())) return;
        // Respawn at arena location; spectator mode is set in eliminatePlayer
        // Just let them respawn in place; spectator mode handles visibility
    }

    // ── PvP only allowed inside arena when RUNNING ──
    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        if (!(event.getDamager() instanceof Player)) return;

        Player victim = (Player) event.getEntity();
        Player attacker = (Player) event.getDamager();

        boolean victimInArena = arena.isInArena(victim.getUniqueId());
        boolean attackerInArena = arena.isInArena(attacker.getUniqueId());

        // Block PvP inside arena during non-battle phases
        if (victimInArena || attackerInArena) {
            if (arena.getState() != ArenaState.RUNNING) {
                event.setCancelled(true);
                return;
            }
        }

        // Block attacking spectators
        if (arena.isSpectator(victim.getUniqueId()) || arena.isSpectator(attacker.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    // ── Player disconnects during arena ──
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player p = event.getPlayer();
        UUID uid = p.getUniqueId();

        if (!arena.isInArena(uid)) return;

        // Treat disconnect as death/elimination
        if (arena.getState() == ArenaState.RUNNING) {
            arena.eliminatePlayer(p, null);
        } else {
            arena.leaveArena(p);
        }
    }
}
