package pl.kitsplugin;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import pl.kitsplugin.command.KitCommand;
import pl.kitsplugin.command.KitReloadCommand;
import pl.kitsplugin.command.KitsCommand;
import pl.kitsplugin.config.KitConfigLoader;
import pl.kitsplugin.config.MessageService;
import pl.kitsplugin.service.KitService;
import pl.kitsplugin.service.PlayerDataStore;

import java.util.Objects;

public final class KitsPlugin extends JavaPlugin {

    private MessageService messages;
    private PlayerDataStore dataStore;
    private KitService kitService;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("messages.yml", false);

        messages = new MessageService(this);
        dataStore = new PlayerDataStore(this);
        kitService = new KitService(this, new KitConfigLoader(this), dataStore, messages);

        KitCommand kitCommand = new KitCommand(kitService, messages);
        KitsCommand kitsCommand = new KitsCommand(kitService, messages);
        KitReloadCommand reloadCommand = new KitReloadCommand(this, messages);

        PluginCommand kit = Objects.requireNonNull(getCommand("kit"));
        PluginCommand kits = Objects.requireNonNull(getCommand("kits"));
        PluginCommand kitreload = Objects.requireNonNull(getCommand("kitreload"));

        kit.setExecutor(kitCommand);
        kit.setTabCompleter(kitCommand);
        kits.setExecutor(kitsCommand);
        kitreload.setExecutor(reloadCommand);
    }

    @Override
    public void onDisable() {
        if (dataStore != null) {
            dataStore.save();
        }
    }

    public void reloadPluginData() {
        reloadConfig();
        messages.reload();
        kitService.reload();
    }
}
