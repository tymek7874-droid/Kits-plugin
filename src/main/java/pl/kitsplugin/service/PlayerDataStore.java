package pl.kitsplugin.service;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class PlayerDataStore {

    private final JavaPlugin plugin;
    private final File file;
    private final Map<UUID, Set<String>> claimed = new HashMap<>();
    private final Map<UUID, Map<String, Long>> cooldown = new HashMap<>();

    public PlayerDataStore(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "playerdata.yml");
        load();
    }

    public boolean hasClaimed(UUID uuid, String kitId) {
        return claimed.getOrDefault(uuid, Set.of()).contains(kitId);
    }

    public void markClaimed(UUID uuid, String kitId) {
        claimed.computeIfAbsent(uuid, ignored -> new HashSet<>()).add(kitId);
    }

    public long getCooldown(UUID uuid, String kitId) {
        return cooldown.getOrDefault(uuid, Map.of()).getOrDefault(kitId, 0L);
    }

    public void setCooldown(UUID uuid, String kitId, long endEpoch) {
        cooldown.computeIfAbsent(uuid, ignored -> new HashMap<>()).put(kitId, endEpoch);
    }

    public void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (Map.Entry<UUID, Set<String>> e : claimed.entrySet()) {
            yaml.set("players." + e.getKey() + ".claimed", new ArrayList<>(e.getValue()));
        }
        for (Map.Entry<UUID, Map<String, Long>> e : cooldown.entrySet()) {
            for (Map.Entry<String, Long> c : e.getValue().entrySet()) {
                yaml.set("players." + e.getKey() + ".cooldowns." + c.getKey(), c.getValue());
            }
        }
        try {
            yaml.save(file);
        } catch (IOException ex) {
            plugin.getLogger().warning("Cannot save playerdata.yml: " + ex.getMessage());
        }
    }

    private void load() {
        if (!file.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection players = yaml.getConfigurationSection("players");
        if (players == null) {
            return;
        }
        for (String uuidText : players.getKeys(false)) {
            UUID uuid;
            try {
                uuid = UUID.fromString(uuidText);
            } catch (IllegalArgumentException ignored) {
                continue;
            }
            ConfigurationSection section = players.getConfigurationSection(uuidText);
            if (section == null) {
                continue;
            }
            claimed.put(uuid, new HashSet<>(section.getStringList("claimed")));
            Map<String, Long> map = new HashMap<>();
            ConfigurationSection c = section.getConfigurationSection("cooldowns");
            if (c != null) {
                for (String key : c.getKeys(false)) {
                    map.put(key, c.getLong(key, 0));
                }
            }
            cooldown.put(uuid, map);
        }
    }
}
