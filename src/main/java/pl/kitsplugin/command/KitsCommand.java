package pl.kitsplugin.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import pl.kitsplugin.config.MessageService;
import pl.kitsplugin.model.KitDefinition;
import pl.kitsplugin.service.KitService;

import java.util.ArrayList;
import java.util.List;

public class KitsCommand implements CommandExecutor {

    private final KitService service;
    private final MessageService messages;

    public KitsCommand(KitService service, MessageService messages) {
        this.service = service;
        this.messages = messages;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        List<String> ids = new ArrayList<>();
        for (KitDefinition kit : service.getKits()) {
            if (!kit.permission().isBlank() && !sender.hasPermission(kit.permission())) {
                continue;
            }
            ids.add(kit.id());
        }
        sender.sendMessage(messages.format("kits.list", "&aDostępne kity: &f%kits%", "%kits%", ids.isEmpty() ? "-" : String.join(", ", ids)));
        return true;
    }
}
