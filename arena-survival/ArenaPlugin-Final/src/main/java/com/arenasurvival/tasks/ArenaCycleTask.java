package com.arenasurvival.tasks;

import com.arenasurvival.ArenaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

public class ArenaCycleTask extends BukkitRunnable {

    private final ArenaPlugin plugin;

    public ArenaCycleTask(ArenaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        plugin.getArenaManager().tick();
    }
}
