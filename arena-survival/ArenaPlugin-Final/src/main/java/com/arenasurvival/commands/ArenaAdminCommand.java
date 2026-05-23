package com.arenasurvival.commands;

import com.arenasurvival.ArenaPlugin;
import com.arenasurvival.arena.ArenaManager;
import com.arenasurvival.utils.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;

/**
 * Comandos admin — /ad
 *
 *   /ad lobby        → define spawn do lobby na posição atual
 *   /ad spawn        → define spawn de batalha na posição atual
 *   /ad espectador   → define spawn dos espectadores na posição atual
 *   /ad abrir        → abre a arena agora (ignora cooldown)
 *   /ad iniciar      → força o início da batalha
 *   /ad parar        → para o evento atual
 *   /ad cooldown <segundos>
 *   /ad minimo <n>
 *   /ad reload
 */
public class ArenaAdminCommand implements CommandExecutor, TabCompleter {

    private final ArenaPlugin plugin;
    private final ArenaManager arena;

    public ArenaAdminCommand(ArenaPlugin plugin) {
        this.plugin = plugin;
        this.arena = plugin.getArenaManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("arenasurvival.admin")) {
            sender.sendMessage(MessageUtil.color("&cSem permissão."));
            return true;
        }

        if (args.length == 0) { sendHelp(sender); return true; }

        switch (args[0].toLowerCase()) {

            // ── Definir locais ───────────────────────────────────
            case "lobby":
                requirePlayer(sender, p -> {
                    arena.setLobbySpawn(p.getLocation());
                    p.sendMessage(MessageUtil.color("&a✔ Lobby definido aqui."));
                });
                break;

            case "spawn":
                requirePlayer(sender, p -> {
                    arena.setArenaSpawn(p.getLocation());
                    p.sendMessage(MessageUtil.color("&a✔ Spawn da arena definido aqui."));
                });
                break;

            case "espectador":
                requirePlayer(sender, p -> {
                    arena.setSpectatorSpawn(p.getLocation());
                    p.sendMessage(MessageUtil.color("&a✔ Local dos espectadores definido aqui."));
                    p.sendMessage(MessageUtil.color(
                        "&7Jogadores eliminados serão teleportados para cá automaticamente."));
                });
                break;

            // ── Controle do evento ───────────────────────────────
            case "abrir":
                arena.forceOpen();
                sender.sendMessage(MessageUtil.color("&a✔ Arena abrirá em instantes."));
                break;

            case "iniciar":
                arena.forceStart();
                sender.sendMessage(MessageUtil.color("&a✔ Forçando início da batalha..."));
                break;

            case "parar":
                arena.forceStop("Parado por um administrador.");
                sender.sendMessage(MessageUtil.color("&c✔ Evento parado. Todos foram devolvidos."));
                break;

            // ── Configurações ────────────────────────────────────
            case "cooldown":
                if (args.length < 2) {
                    sender.sendMessage(MessageUtil.color("&cUso: /ad cooldown <segundos>"));
                    sender.sendMessage(MessageUtil.color("&7Ex: &e/ad cooldown 14400 &7(4 horas)"));
                    break;
                }
                try {
                    long seconds = Long.parseLong(args[1]);
                    plugin.getConfig().set("arena.cooldown", seconds);
                    plugin.saveConfig();
                    sender.sendMessage(MessageUtil.color(
                        "&a✔ Cooldown definido para &e" + MessageUtil.formatTime(seconds)));
                } catch (NumberFormatException e) {
                    sender.sendMessage(MessageUtil.color("&cNúmero inválido."));
                }
                break;

            case "minimo":
                if (args.length < 2) {
                    sender.sendMessage(MessageUtil.color("&cUso: /ad minimo <jogadores>"));
                    break;
                }
                try {
                    int min = Integer.parseInt(args[1]);
                    plugin.getConfig().set("arena.min-players", min);
                    plugin.saveConfig();
                    sender.sendMessage(MessageUtil.color(
                        "&a✔ Mínimo de jogadores definido para &e" + min));
                } catch (NumberFormatException e) {
                    sender.sendMessage(MessageUtil.color("&cNúmero inválido."));
                }
                break;

            case "reload":
                plugin.reloadPlugin();
                sender.sendMessage(MessageUtil.color("&a✔ Config recarregado!"));
                break;

            default:
                sendHelp(sender);
        }

        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(MessageUtil.color("&8&m      &r &c&l Admin - Arena PvP &r&8&m      "));
        sender.sendMessage(MessageUtil.color(""));
        sender.sendMessage(MessageUtil.color("&e&lLocais:"));
        sender.sendMessage(MessageUtil.color("  &e/ad lobby        &7Spawn do lobby (fila de espera)"));
        sender.sendMessage(MessageUtil.color("  &e/ad spawn        &7Spawn dentro da arena (batalha)"));
        sender.sendMessage(MessageUtil.color("  &e/ad espectador   &7Local onde eliminados ficam assistindo"));
        sender.sendMessage(MessageUtil.color(""));
        sender.sendMessage(MessageUtil.color("&e&lControle:"));
        sender.sendMessage(MessageUtil.color("  &e/ad abrir        &7Abre a arena agora"));
        sender.sendMessage(MessageUtil.color("  &e/ad iniciar      &7Força início da batalha"));
        sender.sendMessage(MessageUtil.color("  &e/ad parar        &7Para o evento atual"));
        sender.sendMessage(MessageUtil.color(""));
        sender.sendMessage(MessageUtil.color("&e&lConfigurações:"));
        sender.sendMessage(MessageUtil.color("  &e/ad cooldown <s> &7Ex: 14400 = 4 horas"));
        sender.sendMessage(MessageUtil.color("  &e/ad minimo <n>   &7Mínimo de jogadores"));
        sender.sendMessage(MessageUtil.color("  &e/ad reload       &7Recarrega o config.yml"));
        sender.sendMessage(MessageUtil.color(""));
    }

    @FunctionalInterface
    interface PlayerAction { void run(Player p); }

    private void requirePlayer(CommandSender sender, PlayerAction action) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Apenas jogadores.");
            return;
        }
        action.run((Player) sender);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList(
                "lobby", "spawn", "espectador",
                "abrir", "iniciar", "parar",
                "cooldown", "minimo", "reload"
            );
        }
        return null;
    }
}
