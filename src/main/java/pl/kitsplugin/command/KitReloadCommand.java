package pl.kitsplugin.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import pl.kitsplugin.KitsPlugin;
import pl.kitsplugin.config.MessageService;

public class KitReloadCommand implements CommandExecutor {

    private final KitsPlugin plugin;
    private final MessageService messages;

    public KitReloadCommand(KitsPlugin plugin, MessageService messages) {
        this.plugin = plugin;
        this.messages = messages;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("kits.reload")) {
            sender.sendMessage(messages.get("common.no-permission", "&cBrak uprawnień"));
            return true;
        }
        plugin.reloadPluginData();
        sender.sendMessage(messages.get("reload.success", "&aPrzeładowano konfigurację"));
        return true;
    }
}
