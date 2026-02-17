package pl.tymek24.fafikcodekits.model;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * Reprezentuje kit możliwy do odbioru przez gracza.
 */
public class Kit {
    private final String id;
    private String displayName;
    private String permission;
    private long cooldownSeconds;
    private boolean oneTime;
    private ItemStack icon;
    private List<ItemStack> items;

    public Kit(String id) {
        this.id = id.toLowerCase();
        this.displayName = id;
        this.permission = "fafikcode.kit." + this.id;
        this.cooldownSeconds = 0L;
        this.oneTime = false;
        this.icon = new ItemStack(Material.CHEST);
        this.items = new ArrayList<>();
    }

    public static Kit fromConfig(String id, ConfigurationSection section) {
        Kit kit = new Kit(id);
        kit.displayName = section.getString("display-name", id);
        kit.permission = section.getString("permission", "fafikcode.kit." + id.toLowerCase());
        kit.cooldownSeconds = section.getLong("cooldown", 0L);
        kit.oneTime = section.getBoolean("one-time", false);
        ItemStack configIcon = section.getItemStack("icon");
        if (configIcon != null) {
            kit.icon = configIcon;
        }
        List<ItemStack> loaded = new ArrayList<>();
        List<?> rawItems = section.getList("items", new ArrayList<>());
        for (Object o : rawItems) {
            if (o instanceof ItemStack stack) {
                loaded.add(stack);
            }
        }
        kit.items = loaded;
        return kit;
    }

    public void saveTo(ConfigurationSection section) {
        section.set("display-name", displayName);
        section.set("permission", permission);
        section.set("cooldown", cooldownSeconds);
        section.set("one-time", oneTime);
        section.set("icon", icon);
        section.set("items", items);
    }

    public String buildAdminSummary() {
        ItemMeta meta = icon.getItemMeta();
        String iconName = meta != null && meta.hasDisplayName() ? meta.getDisplayName() : icon.getType().name();
        return String.format("%s | cooldown=%ss | oneTime=%s | items=%d | icon=%s", displayName, cooldownSeconds, oneTime, items.size(), iconName);
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getPermission() { return permission; }
    public void setPermission(String permission) { this.permission = permission; }
    public long getCooldownSeconds() { return cooldownSeconds; }
    public void setCooldownSeconds(long cooldownSeconds) { this.cooldownSeconds = cooldownSeconds; }
    public boolean isOneTime() { return oneTime; }
    public void setOneTime(boolean oneTime) { this.oneTime = oneTime; }
    public ItemStack getIcon() { return icon.clone(); }
    public void setIcon(ItemStack icon) { this.icon = icon == null ? new ItemStack(Material.CHEST) : icon.clone(); }
    public List<ItemStack> getItems() { return new ArrayList<>(items); }
    public void setItems(List<ItemStack> items) { this.items = new ArrayList<>(items); }
}
