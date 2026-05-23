package com.arenasurvival.arena;

import org.bukkit.GameMode;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Location;

import java.util.UUID;

public class ArenaPlayer {

    private final UUID uuid;
    private final String name;

    // Saved state
    private ItemStack[] savedInventory;
    private ItemStack[] savedArmor;
    private ItemStack savedOffhand;
    private Location savedLocation;
    private GameMode savedGameMode;
    private int savedFoodLevel;
    private double savedHealth;

    private boolean alive;
    private int kills;

    public ArenaPlayer(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
        this.alive = true;
        this.kills = 0;
    }

    public UUID getUuid() { return uuid; }
    public String getName() { return name; }

    public ItemStack[] getSavedInventory() { return savedInventory; }
    public void setSavedInventory(ItemStack[] inv) { this.savedInventory = inv; }

    public ItemStack[] getSavedArmor() { return savedArmor; }
    public void setSavedArmor(ItemStack[] armor) { this.savedArmor = armor; }

    public ItemStack getSavedOffhand() { return savedOffhand; }
    public void setSavedOffhand(ItemStack offhand) { this.savedOffhand = offhand; }

    public Location getSavedLocation() { return savedLocation; }
    public void setSavedLocation(Location loc) { this.savedLocation = loc; }

    public GameMode getSavedGameMode() { return savedGameMode; }
    public void setSavedGameMode(GameMode gm) { this.savedGameMode = gm; }

    public int getSavedFoodLevel() { return savedFoodLevel; }
    public void setSavedFoodLevel(int food) { this.savedFoodLevel = food; }

    public double getSavedHealth() { return savedHealth; }
    public void setSavedHealth(double health) { this.savedHealth = health; }

    public boolean isAlive() { return alive; }
    public void setAlive(boolean alive) { this.alive = alive; }

    public int getKills() { return kills; }
    public void addKill() { this.kills++; }
}
