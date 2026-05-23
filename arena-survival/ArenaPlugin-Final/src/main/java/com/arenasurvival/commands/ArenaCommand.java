package com.arenasurvival.commands;

import com.arenasurvival.ArenaPlugin;
import com.arenasurvival.arena.ArenaManager;
import com.arenasurvival.arena.ArenaState;
import com.arenasurvival.stats.PlayerStats;
import com.arenasurvival.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

public class ArenaCommand implements CommandExecutor, TabCompleter {

    private final ArenaPlugin plugin;
    private final ArenaManager arena;

    public ArenaCommand(ArenaPlugin plugin) {
        this.plugin = plugin;
        this.arena = plugin.getArenaManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {

        // /entrar
        if (label.equalsIgnoreCase("entrar")) {
            if (!(sender instanceof Player)) { sender.sendMessage("Apenas jogadores."); return true; }
            Player p = (Player) sender;
            if (!p.hasPermission("arenasurvival.join")) {
                p.sendMessage("\u00a7cSem permissão."); return true;
            }
            arena.joinArena(p);
            return true;
        }

        // /sair
        if (label.equalsIgnoreCase("sair")) {
            if (!(sender instanceof Player)) { sender.sendMessage("Apenas jogadores."); return true; }
            Player p = (Player) sender;
            if (arena.isSpectator(p.getUniqueId())) {
                arena.leaveSpectator(p);
            } else if (arena.isInArena(p.getUniqueId())) {
                arena.leaveArena(p);
            } else {
                p.sendMessage("\u00a7cVocê não está na arena.");
            }
            return true;
        }

        // /arena
        if (label.equalsIgnoreCase("arena")) {
            if (args.length == 0) {
                sendStatus(sender);
                return true;
            }
            
            switch (args[0].toLowerCase()) {
                case "top":
                    if (args.length > 1 && args[1].equalsIgnoreCase("kills")) {
                        sendTopKills(sender);
                    } else {
                        sendTopWins(sender);
                    }
                    break;
                    
                case "stats":
                    if (!(sender instanceof Player) && args.length < 2) {
                        sender.sendMessage("Use: /arena stats <jogador>");
                        return true;
                    }
                    String targetName = args.length > 1 ? args[1] : ((Player) sender).getName();
                    sendStats(sender, targetName);
                    break;
                    
                default:
                    sendStatus(sender);
            }
            return true;
        }

        return true;
    }

    private void sendStatus(CommandSender sender) {
        ArenaState state = arena.getState();
        int min = plugin.getConfig().getInt("arena.min-players", 5);

        sender.sendMessage("\u00a78\u00a7m        \u00a7r \u00a7c\u00a7l⚔ Arena PvP \u00a7r\u00a78\u00a7m        ");
        switch (state) {
            case IDLE:
                sender.sendMessage("\u00a77Status: \u00a7cFechada ⏳");
                sender.sendMessage("\u00a77Abre em: \u00a7e" + MessageUtil.formatTime(arena.getCooldownTimer()));
                break;
            case OPEN:
                sender.sendMessage("\u00a77Status: \u00a7aAberta! ✅");
                sender.sendMessage("\u00a77Jogadores: \u00a7e" + arena.getParticipantCount() + "\u00a77/\u00a7c" + min + " \u00a77necessários");
                sender.sendMessage("\u00a77Fecha em: \u00a7e" + MessageUtil.formatTime(arena.getLobbyTimer()));
                sender.sendMessage("\u00a7a➤ Use \u00a7e/entrar \u00a7apara participar!");
                break;
            case COUNTDOWN:
                sender.sendMessage("\u00a77Status: \u00a7eContagem regressiva... ⚡");
                break;
            case RUNNING:
                sender.sendMessage("\u00a77Status: \u00a7c\u00a7lBATALHA EM ANDAMENTO ⚔");
                sender.sendMessage("\u00a77Participantes: \u00a7e" + arena.getParticipantCount());
                break;
            case ENDING:
                sender.sendMessage("\u00a77Status: \u00a76Encerrando...");
                break;
        }
        sender.sendMessage("\u00a78\u00a7m                                ");
    }

    private void sendTopWins(CommandSender sender) {
        List<PlayerStats> top = plugin.getStatsManager().getTopByWins(5);
        sender.sendMessage("");
        sender.sendMessage("\u00a76\u00a7m          \u00a7r \u00a76\u00a7l🏆 TOP 5 VITÓRIAS \u00a7r\u00a76\u00a7m          ");
        if (top.isEmpty()) {
            sender.sendMessage("\u00a77Nenhuma estatística ainda.");
        } else {
            for (int i = 0; i < top.size(); i++) {
                PlayerStats ps = top.get(i);
                String medal = i == 0 ? "\u00a7e🥇" : i == 1 ? "\u00a77🥈" : i == 2 ? "\u00a76🥉" : "\u00a78•";
                sender.sendMessage(String.format("  %s \u00a7e%s \u00a78│ \u00a7a%d vitórias \u00a78│ \u00a77%.1f%% win rate",
                    medal, ps.getName(), ps.getWins(), ps.getWinRate()));
            }
        }
        sender.sendMessage("\u00a76\u00a7m                                        ");
        sender.sendMessage("");
    }

    private void sendTopKills(CommandSender sender) {
        List<PlayerStats> top = plugin.getStatsManager().getTopByKills(5);
        sender.sendMessage("");
        sender.sendMessage("\u00a7c\u00a7m          \u00a7r \u00a7c\u00a7l⚔ TOP 5 ELIMINAÇÕES \u00a7r\u00a7c\u00a7m          ");
        if (top.isEmpty()) {
            sender.sendMessage("\u00a77Nenhuma estatística ainda.");
        } else {
            for (int i = 0; i < top.size(); i++) {
                PlayerStats ps = top.get(i);
                String medal = i == 0 ? "\u00a7e🥇" : i == 1 ? "\u00a77🥈" : i == 2 ? "\u00a76🥉" : "\u00a78•";
                sender.sendMessage(String.format("  %s \u00a7e%s \u00a78│ \u00a7c%d kills \u00a78│ \u00a77K/D: %.2f",
                    medal, ps.getName(), ps.getKills(), ps.getKD()));
            }
        }
        sender.sendMessage("\u00a7c\u00a7m                                        ");
        sender.sendMessage("");
    }

    private void sendStats(CommandSender sender, String playerName) {
        Player target = Bukkit.getPlayer(playerName);
        if (target == null) {
            sender.sendMessage("\u00a7cJogador não encontrado.");
            return;
        }
        
        PlayerStats ps = plugin.getStatsManager().getStats(target.getUniqueId(), target.getName());
        
        sender.sendMessage("");
        sender.sendMessage("\u00a78\u00a7m      \u00a7r \u00a7e\u00a7lStats de " + ps.getName() + " \u00a7r\u00a78\u00a7m      ");
        sender.sendMessage("\u00a77Vitórias: \u00a7a" + ps.getWins());
        sender.sendMessage("\u00a77Eliminações: \u00a7c" + ps.getKills());
        sender.sendMessage("\u00a77Mortes: \u00a78" + ps.getDeaths());
        sender.sendMessage("\u00a77Participações: \u00a7e" + ps.getParticipations());
        sender.sendMessage("\u00a77K/D: \u00a7b" + String.format("%.2f", ps.getKD()));
        sender.sendMessage("\u00a77Taxa de vitória: \u00a76" + String.format("%.1f%%", ps.getWinRate()));
        sender.sendMessage("\u00a78\u00a7m                            ");
        sender.sendMessage("");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (cmd.getName().equalsIgnoreCase("arena") && args.length == 1) {
            return Arrays.asList("top", "stats");
        }
        return null;
    }
}
