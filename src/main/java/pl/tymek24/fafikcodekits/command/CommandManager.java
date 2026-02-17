package pl.tymek24.fafikcodekits.command;

import org.bukkit.command.PluginCommand;
import pl.tymek24.fafikcodekits.FafikCodeKits;

/**
 * Rejestruje command executory i tab completery.
 */
public class CommandManager {
    public CommandManager(FafikCodeKits plugin) {
        KitsCommand command = new KitsCommand(plugin);
        PluginCommand kits = plugin.getCommand("kits");
        if (kits != null) {
            kits.setExecutor(command);
            kits.setTabCompleter(command);
        }
    }
}
