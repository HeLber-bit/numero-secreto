package com.arenasurvival.stats;

import java.util.UUID;

public class PlayerStats {
    private final UUID uuid;
    private final String name;
    private int wins, kills, deaths, participations;
    
    public PlayerStats(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
    }
    
    public UUID getUuid() { return uuid; }
    public String getName() { return name; }
    public int getWins() { return wins; }
    public void addWin() { wins++; }
    public int getKills() { return kills; }
    public void addKills(int amount) { kills += amount; }
    public int getDeaths() { return deaths; }
    public void addDeath() { deaths++; }
    public int getParticipations() { return participations; }
    public void addParticipation() { participations++; }
    
    public void setWins(int w) { wins = w; }
    public void setKills(int k) { kills = k; }
    public void setDeaths(int d) { deaths = d; }
    public void setParticipations(int p) { participations = p; }
    
    public double getKD() { return deaths == 0 ? kills : (double) kills / deaths; }
    public double getWinRate() { return participations == 0 ? 0 : ((double) wins / participations) * 100; }
}
