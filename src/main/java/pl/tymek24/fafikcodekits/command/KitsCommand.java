package pl.tymek24.fafikcodekits.command;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import pl.tymek24.fafikcodekits.FafikCodeKits;
import pl.tymek24.fafikcodekits.model.Kit;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Obsługa wszystkich aliasów /kits.
 */
public class KitsCommand implements CommandExecutor, TabCompleter {
    private final FafikCodeKits plugin;

    public KitsCommand(FafikCodeKits plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Komenda tylko dla gracza.");
            return true;
        }

        if (label.equalsIgnoreCase("adminkit") && player.hasPermission("fafikcode.kits.admin")) {
            plugin.getGuiManager().openAdmin(player);
            return true;
        }

        if (args.length == 0) {
            plugin.getGuiManager().openPlayer(player);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "reload" -> {
                if (!player.hasPermission("fafikcode.kits.reload")) return noPerm(player);
                plugin.reloadPlugin();
                player.sendMessage("§aPlugin przeładowany.");
            }
            case "give" -> {
                if (!player.hasPermission("fafikcode.kits.give")) return noPerm(player);
                if (args.length < 3) return false;
                String kitId = args[1].toLowerCase();
                Player target = Bukkit.getPlayerExact(args[2]);
                if (target == null) {
                    player.sendMessage("§cGracz offline.");
                    return true;
                }
                plugin.getKitManager().getKit(kitId).ifPresentOrElse(kit -> {
                    plugin.giveKit(target, kit, true);
                    player.sendMessage("§aNadano kit.");
                }, () -> player.sendMessage("§cNie ma takiego kita."));
            }
            case "reset" -> {
                if (!player.hasPermission("fafikcode.kits.admin")) return noPerm(player);
                if (args.length < 3) return false;
                String kitId = args[1].toLowerCase();
                OfflinePlayer offline = Bukkit.getOfflinePlayer(args[2]);
                plugin.getCooldownManager().reset(offline.getUniqueId(), kitId);
                player.sendMessage("§aCooldown zresetowany.");
            }
            default -> plugin.getGuiManager().openPlayer(player);
        }
        return true;
    }

    private boolean noPerm(Player player) {
        player.sendMessage("§cBrak permisji.");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("reload", "give", "reset").stream().filter(s -> s.startsWith(args[0].toLowerCase())).collect(Collectors.toList());
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("give") || args[0].equalsIgnoreCase("reset"))) {
            return plugin.getKitManager().getKits().stream().map(Kit::getId).filter(s -> s.startsWith(args[1].toLowerCase())).collect(Collectors.toList());
        }
        if (args.length == 3 && (args[0].equalsIgnoreCase("give") || args[0].equalsIgnoreCase("reset"))) {
            return Bukkit.getOnlinePlayers().stream().map(Player::getName).filter(Objects::nonNull).filter(s -> s.toLowerCase().startsWith(args[2].toLowerCase())).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}
