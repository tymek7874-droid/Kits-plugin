package pl.kitsplugin.config;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class MessageService {

    private final JavaPlugin plugin;
    private YamlConfiguration config;

    public MessageService(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        config = YamlConfiguration.loadConfiguration(file);
    }

    public String get(String path, String fallback) {
        return ChatColor.translateAlternateColorCodes('&', config.getString(path, fallback));
    }

    public String format(String path, String fallback, String... placeholders) {
        String value = get(path, fallback);
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            value = value.replace(placeholders[i], placeholders[i + 1]);
        }
        return value;
    }
}
