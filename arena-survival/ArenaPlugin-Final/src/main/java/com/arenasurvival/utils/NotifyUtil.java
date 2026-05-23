package com.arenasurvival.utils;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

/**
 * Utilitário de notificações visuais e sonoras para a Arena.
 *
 * Todos os momentos importantes mostram:
 *   - Título grande no centro da tela
 *   - Subtítulo laranja/dourado
 *   - ActionBar persistente (barra abaixo do hotbar)
 *   - Som imersivo
 *   - Mensagem no chat com cor
 */
public class NotifyUtil {

    // Cores base (laranja/dourado para a arena)
    private static final String GOLD    = "\u00a76"; // &6
    private static final String YELLOW  = "\u00a7e"; // &e
    private static final String ORANGE  = "\u00a76"; // &6
    private static final String RED     = "\u00a7c"; // &c
    private static final String GRAY    = "\u00a77"; // &7
    private static final String DARK    = "\u00a78"; // &8
    private static final String BOLD    = "\u00a7l"; // &l
    private static final String RESET   = "\u00a7r"; // &r
    private static final String WHITE   = "\u00a7f"; // &f

    // ── ARENA ABRIU ─────────────────────────────────────────────────
    public static void broadcastArenaOpen(long lobbySeconds) {
        String timeStr = MessageUtil.formatTime(lobbySeconds);

        // Chat
        broadcast("");
        broadcast(DARK + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        broadcast(GOLD + BOLD + "        ⚔  COLISEU ABERTO  ⚔");
        broadcast(DARK + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        broadcast(YELLOW + "  O Coliseu PvP está aberto para inscrições!");
        broadcast(GRAY  + "  Digite " + YELLOW + "/entrar " + GRAY + "para participar da batalha.");
        broadcast(GRAY  + "  A batalha começa em " + GOLD + timeStr + GRAY + ".");
        broadcast(DARK + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        broadcast("");

        // Título + ActionBar para todos
        for (Player p : Bukkit.getOnlinePlayers()) {
            // Título na tela: grande, laranja
            p.sendTitle(
                GOLD + BOLD + "⚔ COLISEU",
                YELLOW + "Aberto! Use /entrar para lutar",
                10, 80, 20  // fadeIn, stay, fadeOut em ticks
            );
            // ActionBar persistente
            sendActionBar(p, GOLD + "⚔ " + YELLOW + "Coliseu aberto! " + GRAY + "Use " + GOLD + "/entrar " + GRAY + "│ " + YELLOW + timeStr + GRAY + " restantes");
            // Som de abertura — corno épico
            p.playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.6f, 1.4f);
            p.playSound(p.getLocation(), Sound.BLOCK_BELL_USE, 1f, 0.8f);
        }
    }

    // ── ARENA FECHOU / CANCELADA ─────────────────────────────────────
    public static void broadcastArenaCancelled(long nextSeconds) {
        String timeStr = MessageUtil.formatTime(nextSeconds);

        broadcast("");
        broadcast(DARK + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        broadcast(RED + BOLD + "      ✖  COLISEU CANCELADO  ✖");
        broadcast(DARK + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        broadcast(GRAY + "  Jogadores insuficientes para iniciar.");
        broadcast(GRAY + "  Próximo Coliseu em " + GOLD + timeStr + GRAY + ".");
        broadcast(DARK + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        broadcast("");

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.sendTitle(
                RED + BOLD + "✖ CANCELADO",
                GRAY + "Jogadores insuficientes",
                10, 60, 20
            );
            sendActionBar(p, GRAY + "Próximo Coliseu em " + GOLD + timeStr);
            p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.8f, 0.5f);
        }
    }

    // ── CONTAGEM REGRESSIVA (só para participantes) ──────────────────
    public static void notifyCountdownTick(Player p, int seconds) {
        String color = seconds <= 3 ? RED : (seconds <= 5 ? YELLOW : GOLD);

        p.sendTitle(
            color + BOLD + seconds,
            YELLOW + "Prepare-se para o combate!",
            2, 22, 2
        );
        sendActionBar(p, GOLD + "⚔ " + color + BOLD + seconds + RESET + GOLD + " segundos para a batalha começar!");

        // Sons diferentes por urgência
        if (seconds <= 3) {
            p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 0.5f + (0.1f * (4 - seconds)));
        } else {
            p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 0.8f, 1f);
        }
    }

    // ── BATALHA INICIADA (participantes) ─────────────────────────────
    public static void notifyBattleStart(Player p) {
        p.sendTitle(
            RED + BOLD + "⚔ BATALHA!",
            YELLOW + "Que o melhor vença!",
            5, 60, 15
        );
        sendActionBar(p, RED + BOLD + "⚔ " + YELLOW + "Combate iniciado! " + GRAY + "Use seu inventário!");
        p.playSound(p.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.5f, 1.3f);
        p.playSound(p.getLocation(), Sound.ITEM_SHIELD_BREAK, 0.6f, 0.9f);
    }

    // Broadcast global de que a batalha começou
    public static void broadcastBattleStart(int players) {
        broadcast("");
        broadcast(DARK + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        broadcast(RED + BOLD + "      ⚔  BATALHA INICIADA  ⚔");
        broadcast(YELLOW + "     " + players + " guerreiros entram no Coliseu!");
        broadcast(DARK + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        broadcast("");

        // Actionbar para espectadores externos
        for (Player p : Bukkit.getOnlinePlayers()) {
            sendActionBar(p, RED + "⚔ " + YELLOW + "Batalha em andamento no Coliseu! " + GRAY + "(" + players + " lutadores)");
        }
    }

    // ── JOGADOR ELIMINADO ─────────────────────────────────────────────
    public static void notifyEliminated(Player dead, String killerName, int remaining) {
        dead.sendTitle(
            RED + BOLD + "☠ ELIMINADO",
            GRAY + "Use " + YELLOW + "/sair" + GRAY + " para ir embora",
            10, 80, 20
        );
        sendActionBar(dead, GRAY + "Você está assistindo como espectador │ " + YELLOW + "/sair" + GRAY + " para sair");

        // Chat só para o eliminado
        dead.sendMessage("");
        dead.sendMessage(RED + BOLD + "  ☠ Você foi eliminado!");
        if (killerName != null) {
            dead.sendMessage(GRAY + "  Eliminado por: " + GOLD + killerName);
        }
        dead.sendMessage(GRAY + "  Restam " + YELLOW + remaining + GRAY + " lutadores.");
        dead.sendMessage(GRAY + "  Use " + YELLOW + "/sair " + GRAY + "para voltar ao servidor.");
        dead.sendMessage("");

        dead.playSound(dead.getLocation(), Sound.ENTITY_PLAYER_DEATH, 1f, 1f);
    }

    // Broadcast de eliminação para todos
    public static void broadcastElimination(String deadName, String killerName, int remaining) {
        if (killerName != null) {
            broadcast(DARK + "  [" + RED + "☠" + DARK + "] " + RED + deadName + GRAY + " foi eliminado por " + GOLD + killerName + GRAY + " · " + YELLOW + remaining + GRAY + " restantes");
        } else {
            broadcast(DARK + "  [" + RED + "☠" + DARK + "] " + RED + deadName + GRAY + " foi eliminado · " + YELLOW + remaining + GRAY + " restantes");
        }

        // Actionbar para participantes vivos
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (remaining > 0) {
                sendActionBar(p, RED + "☠ " + deadName + GRAY + " eliminado │ " + YELLOW + remaining + GRAY + " restantes");
            }
        }
    }

    // ── VENCEDOR ─────────────────────────────────────────────────────
    public static void broadcastWinner(String winnerName, int kills, String rewardName) {
        broadcast("");
        broadcast(GOLD + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        broadcast(GOLD + BOLD + "      🏆  VENCEDOR DO COLISEU  🏆");
        broadcast(GOLD + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        broadcast(YELLOW + "        " + GOLD + BOLD + winnerName + RESET + YELLOW + " dominou o Coliseu!");
        broadcast(GRAY + "        Eliminações: " + GOLD + kills + "  │  Recompensa: " + YELLOW + rewardName);
        broadcast(GOLD + "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
        broadcast("");

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.sendTitle(
                GOLD + BOLD + "🏆 " + winnerName,
                YELLOW + "Dominou o Coliseu!",
                15, 120, 25
            );
            sendActionBar(p, GOLD + "🏆 " + YELLOW + winnerName + GRAY + " venceu o Coliseu com " + GOLD + kills + GRAY + " eliminações!");
            p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.7f, 1f);
        }
    }

    public static void notifyWinnerPlayer(Player p) {
        // Sons extras só para o vencedor
        p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
        p.playSound(p.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1f, 1.2f);
        p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
    }

    // ── ENTRADA NA ARENA ─────────────────────────────────────────────
    public static void notifyJoined(Player p, int current, int min) {
        p.sendTitle(
            GOLD + BOLD + "⚔ INSCRITO!",
            GRAY + "Aguardando " + YELLOW + min + GRAY + " guerreiros...",
            8, 40, 10
        );
        sendActionBar(p, GOLD + "✔ " + YELLOW + "Você entrou no Coliseu! " + GRAY + current + "/" + min + " jogadores");
        p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1.5f);
    }

    // ── SAIU DA ARENA ────────────────────────────────────────────────
    public static void notifyLeft(Player p) {
        p.sendTitle(
            GRAY + "Saindo...",
            GRAY + "Até a próxima!",
            5, 30, 10
        );
        p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.6f, 1f);
    }

    // ── HELPERS ──────────────────────────────────────────────────────
    private static void broadcast(String msg) {
        Bukkit.broadcastMessage(msg);
    }

    /**
     * Envia ActionBar (barra acima do hotbar).
     * Compatível com Spigot/Arclight 1.16.5.
     */
    public static void sendActionBar(Player player, String message) {
        try {
            // Spigot 1.16+ tem spigot().sendMessage com ChatMessageType
            player.spigot().sendMessage(
                net.md_5.bungee.api.ChatMessageType.ACTION_BAR,
                net.md_5.bungee.api.chat.TextComponent.fromLegacyText(message)
            );
        } catch (Exception e) {
            // Fallback: manda no chat
            player.sendMessage(message);
        }
    }

    public static void sendActionBarAll(String message) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            sendActionBar(p, message);
        }
    }
}
