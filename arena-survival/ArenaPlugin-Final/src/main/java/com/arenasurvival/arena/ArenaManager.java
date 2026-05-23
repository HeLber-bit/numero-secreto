package com.arenasurvival.arena;

import com.arenasurvival.ArenaPlugin;
import com.arenasurvival.listeners.ProtectionListener;
import com.arenasurvival.utils.MessageUtil;
import com.arenasurvival.utils.NotifyUtil;
import com.arenasurvival.utils.RewardBuilder;
import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ArenaManager {

    private final ArenaPlugin plugin;

    private ArenaState state = ArenaState.IDLE;

    private final Map<UUID, ArenaPlayer> participants = new ConcurrentHashMap<>();
    private final Set<UUID> spectators = new HashSet<>();
    // Jogadores que morreram enquanto a arena estava encerrando (ainda na tela de morte)
    private final Map<UUID, ArenaPlayer> pendingReturn = new ConcurrentHashMap<>();

    private long cooldownTimer = 0;
    private long lobbyTimer    = 0;
    private long countdownTimer = 0;

    private int totalParticipants = 0;

    private Location lobbySpawn;
    private Location arenaSpawn;
    private Location spectatorSpawn;

    // ActionBar ticker — atualiza a barra a cada segundo para não sumir
    private long actionBarTick = 0;

    public ArenaManager(ArenaPlugin plugin) {
        this.plugin = plugin;
        loadLocations();
        cooldownTimer = plugin.getConfig().getLong("arena.cooldown", 14400);
    }

    public void reloadConfig() {
        loadLocations();
    }

    private void loadLocations() {
        lobbySpawn      = loadLocation("arena.lobby-spawn");
        arenaSpawn      = loadLocation("arena.arena-spawn");
        spectatorSpawn  = loadLocation("arena.spectator-spawn");
    }

    private Location loadLocation(String path) {
        ConfigurationSection sec = plugin.getConfig().getConfigurationSection(path);
        if (sec == null) return null;
        World w = Bukkit.getWorld(sec.getString("world", "world"));
        if (w == null) return null;
        return new Location(w,
            sec.getDouble("x"), sec.getDouble("y"), sec.getDouble("z"),
            (float) sec.getDouble("yaw"), (float) sec.getDouble("pitch"));
    }

    // ═════════════════════════════════════════════════════════════════
    //  TICK — chamado a cada segundo
    // ═════════════════════════════════════════════════════════════════

    public void tick() {
        actionBarTick++;

        switch (state) {
            case IDLE:      tickIdle();      break;
            case OPEN:      tickOpen();      break;
            case COUNTDOWN: tickCountdown(); break;
            case RUNNING:   tickRunning();   break;
        }
    }

    private void tickIdle() {
        if (cooldownTimer > 0) {
            cooldownTimer--;

            // ActionBar mostrando o tempo restante para o próximo evento (a cada 5s)
            if (actionBarTick % 5 == 0) {
                NotifyUtil.sendActionBarAll(
                    "\u00a78⚔ \u00a77Próximo Coliseu em \u00a76" + MessageUtil.formatTime(cooldownTimer));
            }
            return;
        }
        openArena();
    }

    private void tickOpen() {
        if (lobbyTimer > 0) {
            lobbyTimer--;

            // ActionBar persistente durante o lobby
            if (actionBarTick % 2 == 0) {
                int min = plugin.getConfig().getInt("arena.min-players", 5);
                String bar = "\u00a76⚔ \u00a7eColiseu Aberto! \u00a77"
                    + participants.size() + "/" + min + " guerreiros \u00a77│ \u00a7e"
                    + MessageUtil.formatTime(lobbyTimer);
                NotifyUtil.sendActionBarAll(bar);
            }

            // Avisos no chat em momentos específicos
            if (lobbyTimer == 60 || lobbyTimer == 30) {
                int min = plugin.getConfig().getInt("arena.min-players", 5);
                Bukkit.broadcastMessage(
                    "\u00a76⚔ \u00a7eColiseu fecha em \u00a76" + MessageUtil.formatTime(lobbyTimer)
                    + "\u00a7e! Participantes: \u00a7a" + participants.size() + "\u00a7e/\u00a7c" + min
                    + "\u00a7e — \u00a7a/entrar");
            }

        } else {
            int min = plugin.getConfig().getInt("arena.min-players", 5);
            if (participants.size() < min) {
                cancelArena();
            } else {
                startCountdown();
            }
        }
    }

    private void tickCountdown() {
        if (countdownTimer > 0) {
            int t = (int) countdownTimer;

            // Titulo de contagem para participantes
            for (UUID uid : participants.keySet()) {
                Player p = Bukkit.getPlayer(uid);
                if (p != null) NotifyUtil.notifyCountdownTick(p, t);
            }

            // Espectadores veem no actionbar
            for (UUID uid : spectators) {
                Player p = Bukkit.getPlayer(uid);
                if (p != null) NotifyUtil.sendActionBar(p,
                    "\u00a76⚔ \u00a7eBatalha começa em \u00a7c" + t + " \u00a7esegundos!");
            }

            countdownTimer--;
        } else {
            startBattle();
        }
    }

    private void tickRunning() {
        // ActionBar para participantes vivos com contagem de sobreviventes
        List<ArenaPlayer> alive = getAlivePlayers();
        if (actionBarTick % 2 == 0) {
            for (ArenaPlayer ap : alive) {
                Player p = Bukkit.getPlayer(ap.getUuid());
                if (p != null) {
                    NotifyUtil.sendActionBar(p,
                        "\u00a7c\u00a7l⚔ \u00a7eBatalha! \u00a77│ \u00a7e" + alive.size()
                        + " \u00a77sobreviventes restantes \u00a77│ \u00a7cElim.: \u00a7e" + ap.getKills());
                }
            }
        }

        if (alive.size() <= 1) {
            endArena(alive.isEmpty() ? null : alive.get(0));
        }
    }

    // ═════════════════════════════════════════════════════════════════
    //  TRANSIÇÕES DE ESTADO
    // ═════════════════════════════════════════════════════════════════

    private void openArena() {
        state = ArenaState.OPEN;
        participants.clear();
        spectators.clear();
        lobbyTimer = plugin.getConfig().getLong("arena.lobby-wait", 120);

        // 🔥 Título laranja/dourado + som + chat formatado
        NotifyUtil.broadcastArenaOpen(lobbyTimer);
    }

    private void cancelArena() {
        returnAllPlayers();
        participants.clear();
        spectators.clear();

        long cd = plugin.getConfig().getLong("arena.cooldown", 14400);
        cooldownTimer = cd;
        state = ArenaState.IDLE;

        // ❌ Título vermelho de cancelamento
        NotifyUtil.broadcastArenaCancelled(cd);
    }

    private void startCountdown() {
        state = ArenaState.COUNTDOWN;
        countdownTimer = plugin.getConfig().getLong("arena.countdown", 10);

        for (UUID uid : new HashSet<>(participants.keySet())) {
            Player p = Bukkit.getPlayer(uid);
            if (p == null) { participants.remove(uid); continue; }
            if (arenaSpawn != null) p.teleport(arenaSpawn);
            p.setWalkSpeed(0f);
        }

        // Aviso global de que vai começar
        Bukkit.broadcastMessage("");
        Bukkit.broadcastMessage(
            "\u00a76\u00a7l⚔ \u00a7eBatalha do Coliseu começa em \u00a7c"
            + (int) countdownTimer + " \u00a7esegundos com \u00a7a"
            + participants.size() + " \u00a7eguerreiros!");
        Bukkit.broadcastMessage("");
    }

    private void startBattle() {
        state = ArenaState.RUNNING;
        totalParticipants = participants.size();

        for (UUID uid : participants.keySet()) {
            Player p = Bukkit.getPlayer(uid);
            if (p == null) continue;
            p.setWalkSpeed(0.2f);
            p.setHealth(p.getMaxHealth());
            p.setFoodLevel(20);
            p.setSaturation(20f);

            // 🗡️ Título de batalha para cada participante
            NotifyUtil.notifyBattleStart(p);
        }

        // Broadcast global
        NotifyUtil.broadcastBattleStart(totalParticipants);
    }

    private void endArena(ArenaPlayer winner) {
        state = ArenaState.ENDING;

        if (winner != null) {
            Player wp = Bukkit.getPlayer(winner.getUuid());

            ConfigurationSection rewardCfg = plugin.getConfig().getConfigurationSection("reward");
            ItemStack rewardItem = RewardBuilder.build(rewardCfg, winner.getName(), totalParticipants);
            String rewardName = rewardCfg != null
                ? MessageUtil.color(rewardCfg.getString("name", "Item"))
                : "Recompensa";

            // 🏆 Broadcast dourado do vencedor para TODO o servidor
            NotifyUtil.broadcastWinner(winner.getName(), winner.getKills(), rewardName);

            if (wp != null) {
                // Sons extras só para o vencedor
                NotifyUtil.notifyWinnerPlayer(wp);
                wp.getInventory().addItem(rewardItem);
                wp.sendMessage("\u00a76\u00a7l⚔ Você recebeu: \u00a7r" + rewardName);
            }
        } else {
            Bukkit.broadcastMessage("\u00a7c\u00a7lNenhum sobrevivente. Sem vencedor desta vez.");
        }

        // Devolve todos após 4 segundos
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            returnAllPlayers();
            participants.clear();
            spectators.clear();

            long cd = plugin.getConfig().getLong("arena.cooldown", 14400);
            cooldownTimer = cd;
            state = ArenaState.IDLE;

            // ActionBar informando próxima arena
            NotifyUtil.sendActionBarAll(
                "\u00a77Próximo Coliseu em \u00a76" + MessageUtil.formatTime(cd));
            Bukkit.broadcastMessage(
                "\u00a78⚔ \u00a77Próximo Coliseu em \u00a76" + MessageUtil.formatTime(cd) + "\u00a77.");
        }, 80L);
    }

    // ═════════════════════════════════════════════════════════════════
    //  GERENCIAMENTO DE JOGADORES
    // ═════════════════════════════════════════════════════════════════

    public boolean joinArena(Player player) {
        if (state != ArenaState.OPEN) {
            player.sendMessage(MessageUtil.get("arena-not-open")); return false;
        }

        // Validações extras
        if (!player.isOnline() || player.isDead()) {
            player.sendMessage("§cVocê não pode entrar agora.");
            return false;
        }

        // Checkar itens proibidos
        ProtectionListener protListener = new ProtectionListener(plugin);
        if (protListener.hasForbiddenItems(player)) {
            player.sendMessage("§c§l✖ §cVocê tem itens proibidos no inventário!");
            player.sendMessage("§7Remova-os e tente novamente.");
            return false;
        }
        if (participants.containsKey(player.getUniqueId())) {
            player.sendMessage(MessageUtil.get("already-in-arena")); return false;
        }
        int max = plugin.getConfig().getInt("arena.max-players", 30);
        if (participants.size() >= max) {
            player.sendMessage(MessageUtil.get("arena-full", "{max}", String.valueOf(max))); return false;
        }

        ArenaPlayer ap = new ArenaPlayer(player.getUniqueId(), player.getName());
        ap.setSavedInventory(player.getInventory().getContents().clone());
        ap.setSavedArmor(player.getInventory().getArmorContents().clone());
        ap.setSavedOffhand(player.getInventory().getItemInOffHand().clone());
        ap.setSavedLocation(player.getLocation().clone());
        ap.setSavedGameMode(player.getGameMode());
        ap.setSavedHealth(player.getHealth());
        ap.setSavedFoodLevel(player.getFoodLevel());

        participants.put(player.getUniqueId(), ap);

        if (lobbySpawn != null) player.teleport(lobbySpawn);
        player.setGameMode(GameMode.SURVIVAL);

        int min = plugin.getConfig().getInt("arena.min-players", 5);

        // ✔ Título de confirmação de inscrição
        NotifyUtil.notifyJoined(player, participants.size(), min);

        // Broadcast no chat
        Bukkit.broadcastMessage(
            "\u00a7a" + player.getName() + "\u00a7e entrou no Coliseu! \u00a77("
            + participants.size() + "/" + min + " guerreiros)");

        return true;
    }

    public boolean leaveArena(Player player) {
        UUID uid = player.getUniqueId();
        if (!participants.containsKey(uid) && !spectators.contains(uid)) {
            player.sendMessage("\u00a7cVocê não está na arena."); return false;
        }

        if (spectators.contains(uid)) {
            return leaveSpectator(player);
        }

        ArenaPlayer ap = participants.remove(uid);
        returnPlayer(player, ap);
        NotifyUtil.notifyLeft(player);

        if (state == ArenaState.OPEN || state == ArenaState.COUNTDOWN) {
            Bukkit.broadcastMessage(
                "\u00a7c" + player.getName() + "\u00a77 saiu do Coliseu.");
        } else if (state == ArenaState.RUNNING) {
            eliminatePlayer(player, null);
        }
        return true;
    }

    public boolean leaveSpectator(Player player) {
        UUID uid = player.getUniqueId();
        if (!spectators.contains(uid)) return false;

        ArenaPlayer ap = participants.get(uid);
        spectators.remove(uid);
        participants.remove(uid);
        returnPlayer(player, ap);

        player.sendMessage("\u00a7aVocê saiu da arena. Até a próxima!");
        NotifyUtil.notifyLeft(player);
        return true;
    }

    public void eliminatePlayer(Player player, Player killer) {
        UUID uid = player.getUniqueId();
        ArenaPlayer ap = participants.get(uid);
        if (ap == null) return;

        ap.setAlive(false);
        spectators.add(uid);

        if (killer != null) {
            ArenaPlayer killerAp = participants.get(killer.getUniqueId());
            if (killerAp != null) killerAp.addKill();
        }

        int remaining = (int) participants.values().stream().filter(ArenaPlayer::isAlive).count();

        // ☠ Título vermelho de eliminação + actionbar + sons
        NotifyUtil.notifyEliminated(player, killer != null ? killer.getName() : null, remaining);

        // Broadcast para todos
        NotifyUtil.broadcastElimination(
            player.getName(), killer != null ? killer.getName() : null, remaining);

        // Teleporta para a cabine de espectadores
        player.setGameMode(GameMode.SPECTATOR);
        for (PotionEffect e : player.getActivePotionEffects()) player.removePotionEffect(e.getType());
        if (spectatorSpawn != null) player.teleport(spectatorSpawn);
    }

    public void forceStop(String reason) {
        Bukkit.broadcastMessage("\u00a7c[Arena] Evento cancelado: " + reason);
        returnAllPlayers();
        participants.clear();
        spectators.clear();
        cooldownTimer = plugin.getConfig().getLong("arena.cooldown", 14400);
        state = ArenaState.IDLE;
    }

    private void returnAllPlayers() {
        for (Map.Entry<UUID, ArenaPlayer> e : participants.entrySet()) {
            Player p = Bukkit.getPlayer(e.getKey());
            if (p == null) continue;
            if (p.isDead()) {
                // Jogador ainda está na tela de morte — guarda para devolver no onRespawn
                pendingReturn.put(e.getKey(), e.getValue());
            } else {
                returnPlayer(p, e.getValue());
            }
        }
    }

    public ArenaPlayer consumePendingReturn(UUID uid) {
        return pendingReturn.remove(uid);
    }

    private void returnPlayer(Player player, ArenaPlayer ap) {
        if (ap == null) return;
        player.setGameMode(ap.getSavedGameMode() != null ? ap.getSavedGameMode() : GameMode.SURVIVAL);
        player.getInventory().setContents(ap.getSavedInventory());
        player.getInventory().setArmorContents(ap.getSavedArmor());
        if (ap.getSavedOffhand() != null) player.getInventory().setItemInOffHand(ap.getSavedOffhand());
        player.setHealth(Math.min(ap.getSavedHealth(), player.getMaxHealth()));
        player.setFoodLevel(ap.getSavedFoodLevel());
        player.setWalkSpeed(0.2f);
        for (PotionEffect e : player.getActivePotionEffects()) player.removePotionEffect(e.getType());
        if (ap.getSavedLocation() != null) player.teleport(ap.getSavedLocation());
    }

    // ═════════════════════════════════════════════════════════════════
    //  HELPERS
    // ═════════════════════════════════════════════════════════════════

    private List<ArenaPlayer> getAlivePlayers() {
        List<ArenaPlayer> alive = new ArrayList<>();
        for (ArenaPlayer ap : participants.values()) {
            if (ap.isAlive() && Bukkit.getPlayer(ap.getUuid()) != null) alive.add(ap);
        }
        return alive;
    }

    public boolean isInArena(UUID uid)    { return participants.containsKey(uid); }
    public boolean isSpectator(UUID uid)  { return spectators.contains(uid); }
    public ArenaState getState()          { return state; }
    public Location getSpectatorSpawn()   { return spectatorSpawn; }
    public long getCooldownTimer()        { return cooldownTimer; }
    public long getLobbyTimer()           { return lobbyTimer; }
    public int getParticipantCount()      { return participants.size(); }

    public void setLobbySpawn(Location loc)     { this.lobbySpawn = loc;     saveLocation("arena.lobby-spawn", loc); }
    public void setArenaSpawn(Location loc)     { this.arenaSpawn = loc;     saveLocation("arena.arena-spawn", loc); }
    public void setSpectatorSpawn(Location loc) { this.spectatorSpawn = loc; saveLocation("arena.spectator-spawn", loc); }

    private void saveLocation(String path, Location loc) {
        plugin.getConfig().set(path + ".world", loc.getWorld().getName());
        plugin.getConfig().set(path + ".x", loc.getX());
        plugin.getConfig().set(path + ".y", loc.getY());
        plugin.getConfig().set(path + ".z", loc.getZ());
        plugin.getConfig().set(path + ".yaw",   (double) loc.getYaw());
        plugin.getConfig().set(path + ".pitch",  (double) loc.getPitch());
        plugin.saveConfig();
    }

    public void forceOpen() {
        if (state != ArenaState.IDLE) return;
        cooldownTimer = 0;
    }

    public void forceStart() {
        if (state != ArenaState.OPEN) return;
        int min = plugin.getConfig().getInt("arena.min-players", 5);
        if (participants.size() < min) {
            Bukkit.broadcastMessage("\u00a7cJogadores insuficientes: "
                + participants.size() + "/" + min);
            return;
        }
        startCountdown();
    }
}
