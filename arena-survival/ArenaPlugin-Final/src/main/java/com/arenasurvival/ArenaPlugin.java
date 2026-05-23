package com.arenasurvival;

import com.arenasurvival.arena.ArenaManager;
import com.arenasurvival.commands.ArenaCommand;
import com.arenasurvival.commands.ArenaAdminCommand;
import com.arenasurvival.listeners.ArenaListener;
import com.arenasurvival.listeners.ProtectionListener;
import com.arenasurvival.stats.StatsManager;
import com.arenasurvival.tasks.ArenaCycleTask;
import org.bukkit.plugin.java.JavaPlugin;

public class ArenaPlugin extends JavaPlugin {

    private static ArenaPlugin instance;
    private ArenaManager arenaManager;
    private StatsManager statsManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        arenaManager = new ArenaManager(this);
        statsManager = new StatsManager(this);

        ArenaCommand arenaCmd = new ArenaCommand(this);
        ArenaAdminCommand adminCmd = new ArenaAdminCommand(this);

        // Player commands
        getCommand("entrar").setExecutor(arenaCmd);
        getCommand("sair").setExecutor(arenaCmd);
        getCommand("arena").setExecutor(arenaCmd);

        // Admin command
        getCommand("ad").setExecutor(adminCmd);
        getCommand("ad").setTabCompleter(adminCmd);

        // Listeners
        getServer().getPluginManager().registerEvents(new ArenaListener(this), this);
        getServer().getPluginManager().registerEvents(new ProtectionListener(this), this);

        // Tick a cada segundo
        new ArenaCycleTask(this).runTaskTimer(this, 20L, 20L);

        getLogger().info("=================================");
        getLogger().info("  ArenaSurvival v2.0.0 ativado!");
        getLogger().info("  Comandos: /entrar /sair /arena /ad");
        getLogger().info("  Stats: " + (getConfig().getBoolean("stats.enabled", true) ? "ATIVADAS" : "desativadas"));
        getLogger().info("=================================");
    }

    @Override
    public void onDisable() {
        if (arenaManager != null) arenaManager.forceStop("Servidor desligando...");
        if (statsManager != null) statsManager.save();
    }

    public static ArenaPlugin getInstance() { return instance; }
    public ArenaManager getArenaManager() { return arenaManager; }
    public StatsManager getStatsManager() { return statsManager; }

    public void reloadPlugin() {
        reloadConfig();
        arenaManager.reloadConfig();
    }
}
