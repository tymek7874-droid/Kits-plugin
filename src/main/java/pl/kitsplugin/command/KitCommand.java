package pl.kitsplugin.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import pl.kitsplugin.config.MessageService;
import pl.kitsplugin.model.KitDefinition;
import pl.kitsplugin.service.KitService;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class KitCommand implements CommandExecutor, TabCompleter {

    private final KitService service;
    private final MessageService messages;

    public KitCommand(KitService service, MessageService messages) {
        this.service = service;
        this.messages = messages;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(messages.get("common.player-only", "&cTylko gracz"));
            return true;
        }
        if (args.length < 1) {
            player.sendMessage(messages.get("kit.usage", "&e/kit <nazwa>"));
            return true;
        }
        player.sendMessage(service.mapMessage(service.claim(player, args[0])));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }
        String prefix = args[0].toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (KitDefinition kit : service.getKits()) {
            if (!kit.permission().isBlank() && !sender.hasPermission(kit.permission())) {
                continue;
            }
            if (kit.id().startsWith(prefix)) {
                out.add(kit.id());
            }
        }
        return out;
    }
}
