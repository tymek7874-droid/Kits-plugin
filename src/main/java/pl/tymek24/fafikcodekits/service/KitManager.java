package pl.tymek24.fafikcodekits.service;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import pl.tymek24.fafikcodekits.FafikCodeKits;
import pl.tymek24.fafikcodekits.model.Kit;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Odpowiada za ładowanie i zapis kitów.
 */
public class KitManager {
    private final FafikCodeKits plugin;
    private final Map<String, Kit> kits = new LinkedHashMap<>();
    private File file;
    private YamlConfiguration config;

    public KitManager(FafikCodeKits plugin) {
        this.plugin = plugin;
    }

    public void load() {
        file = new File(plugin.getDataFolder(), "kits.yml");
        config = YamlConfiguration.loadConfiguration(file);
        kits.clear();
        ConfigurationSection section = config.getConfigurationSection("kits");
        if (section == null) return;
        for (String key : section.getKeys(false)) {
            ConfigurationSection child = section.getConfigurationSection(key);
            if (child != null) {
                kits.put(key.toLowerCase(), Kit.fromConfig(key, child));
            }
        }
    }

    public void save() {
        config.set("kits", null);
        ConfigurationSection root = config.createSection("kits");
        for (Kit kit : kits.values()) {
            ConfigurationSection sec = root.createSection(kit.getId());
            kit.saveTo(sec);
        }
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Nie udało się zapisać kits.yml: " + e.getMessage());
        }
    }

    public Collection<Kit> getKits() { return kits.values(); }
    public Optional<Kit> getKit(String id) { return Optional.ofNullable(kits.get(id.toLowerCase())); }
    public void upsert(Kit kit) { kits.put(kit.getId(), kit); }
    public void remove(String id) { kits.remove(id.toLowerCase()); }
}
