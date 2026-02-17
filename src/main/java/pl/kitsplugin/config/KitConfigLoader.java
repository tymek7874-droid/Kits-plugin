package pl.kitsplugin.config;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import pl.kitsplugin.model.KitDefinition;

import java.util.*;

public class KitConfigLoader {

    private final JavaPlugin plugin;

    public KitConfigLoader(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public Map<String, KitDefinition> loadKits() {
        Map<String, KitDefinition> kits = new LinkedHashMap<>();
        ConfigurationSection root = plugin.getConfig().getConfigurationSection("kits");
        if (root == null) {
            return kits;
        }

        for (String id : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(id);
            if (section == null) {
                continue;
            }

            List<ItemStack> items = new ArrayList<>();
            ConfigurationSection itemsSec = section.getConfigurationSection("items");
            if (itemsSec != null) {
                for (String itemKey : itemsSec.getKeys(false)) {
                    ItemStack item = parseItem(itemsSec.getConfigurationSection(itemKey));
                    if (item != null) {
                        items.add(item);
                    }
                }
            }

            Map<String, ItemStack> armor = new LinkedHashMap<>();
            ConfigurationSection armorSec = section.getConfigurationSection("armor");
            if (armorSec != null) {
                for (String slot : List.of("helmet", "chestplate", "leggings", "boots")) {
                    ItemStack item = parseItem(armorSec.getConfigurationSection(slot));
                    if (item != null) {
                        armor.put(slot, item);
                    }
                }
            }

            kits.put(id.toLowerCase(Locale.ROOT), new KitDefinition(
                    id.toLowerCase(Locale.ROOT),
                    section.getString("display-name", id),
                    section.getString("permission", ""),
                    Math.max(0, section.getLong("cooldown-seconds", 0)),
                    section.getBoolean("one-time", false),
                    section.getBoolean("clear-inventory", false),
                    items,
                    armor
            ));
        }

        return kits;
    }

    private ItemStack parseItem(ConfigurationSection section) {
        if (section == null) {
            return null;
        }
        Material material = Material.matchMaterial(section.getString("material", "STONE"));
        if (material == null) {
            return null;
        }
        ItemStack item = new ItemStack(material, Math.max(1, section.getInt("amount", 1)));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (section.contains("name")) {
                meta.setDisplayName(color(section.getString("name", "")));
            }
            if (section.contains("lore")) {
                meta.setLore(section.getStringList("lore").stream().map(this::color).toList());
            }
            ConfigurationSection enchants = section.getConfigurationSection("enchants");
            if (enchants != null) {
                for (String enchant : enchants.getKeys(false)) {
                    Enchantment found = Enchantment.getByName(enchant.toUpperCase(Locale.ROOT));
                    if (found != null) {
                        meta.addEnchant(found, enchants.getInt(enchant, 1), true);
                    }
                }
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
