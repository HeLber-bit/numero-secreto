package com.arenasurvival.stats;

import com.arenasurvival.ArenaPlugin;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class StatsManager {
    private final ArenaPlugin plugin;
    private final File statsFile;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final Map<UUID, PlayerStats> stats = new ConcurrentHashMap<>();
    
    public StatsManager(ArenaPlugin plugin) {
        this.plugin = plugin;
        this.statsFile = new File(plugin.getDataFolder(), "stats.json");
        load();
    }
    
    public PlayerStats getStats(UUID uuid, String name) {
        return stats.computeIfAbsent(uuid, k -> new PlayerStats(uuid, name));
    }
    
    public void addWin(UUID uuid, String name, int kills) {
        PlayerStats ps = getStats(uuid, name);
        ps.addWin();
        ps.addKills(kills);
        ps.addParticipation();
        save();
    }
    
    public void addParticipation(UUID uuid, String name) {
        getStats(uuid, name).addParticipation();
        save();
    }
    
    public void addDeath(UUID uuid, String name) {
        getStats(uuid, name).addDeath();
        save();
    }
    
    public void addKill(UUID uuid, String name) {
        getStats(uuid, name).addKills(1);
        save();
    }
    
    public List<PlayerStats> getTopByWins(int limit) {
        return stats.values().stream()
            .sorted((a, b) -> Integer.compare(b.getWins(), a.getWins()))
            .limit(limit)
            .collect(Collectors.toList());
    }
    
    public List<PlayerStats> getTopByKills(int limit) {
        return stats.values().stream()
            .sorted((a, b) -> Integer.compare(b.getKills(), a.getKills()))
            .limit(limit)
            .collect(Collectors.toList());
    }
    
    private void load() {
        if (!statsFile.exists()) return;
        try (Reader reader = new FileReader(statsFile)) {
            List<Map<String, Object>> data = gson.fromJson(reader, 
                new TypeToken<List<Map<String, Object>>>(){}.getType());
            if (data == null) return;
            for (Map<String, Object> e : data) {
                UUID uuid = UUID.fromString((String) e.get("uuid"));
                PlayerStats ps = new PlayerStats(uuid, (String) e.get("name"));
                ps.setWins(((Number) e.getOrDefault("wins", 0)).intValue());
                ps.setKills(((Number) e.getOrDefault("kills", 0)).intValue());
                ps.setDeaths(((Number) e.getOrDefault("deaths", 0)).intValue());
                ps.setParticipations(((Number) e.getOrDefault("participations", 0)).intValue());
                stats.put(uuid, ps);
            }
            plugin.getLogger().info("Stats carregadas: " + stats.size() + " jogadores");
        } catch (Exception e) {
            plugin.getLogger().warning("Erro ao carregar stats: " + e.getMessage());
        }
    }
    
    public void save() {
        try {
            if (!statsFile.exists()) {
                statsFile.getParentFile().mkdirs();
                statsFile.createNewFile();
            }
            List<Map<String, Object>> data = new ArrayList<>();
            for (PlayerStats ps : stats.values()) {
                Map<String, Object> e = new HashMap<>();
                e.put("uuid", ps.getUuid().toString());
                e.put("name", ps.getName());
                e.put("wins", ps.getWins());
                e.put("kills", ps.getKills());
                e.put("deaths", ps.getDeaths());
                e.put("participations", ps.getParticipations());
                data.add(e);
            }
            try (Writer writer = new FileWriter(statsFile)) {
                gson.toJson(data, writer);
            }
        } catch (IOException e) {
            plugin.getLogger().warning("Erro ao salvar stats: " + e.getMessage());
        }
    }
}
