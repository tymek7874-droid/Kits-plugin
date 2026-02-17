package pl.kitsplugin.service;

import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;
import pl.kitsplugin.config.KitConfigLoader;
import pl.kitsplugin.config.MessageService;
import pl.kitsplugin.model.KitDefinition;

import java.time.Instant;
import java.util.*;

public class KitService {

    public enum ResultType {
        SUCCESS, NOT_FOUND, NO_PERMISSION, ALREADY_CLAIMED, COOLDOWN
    }

    public record ClaimResult(ResultType type, KitDefinition kit, long remaining) {
    }

    private final JavaPlugin plugin;
    private final KitConfigLoader loader;
    private final PlayerDataStore store;
    private final MessageService messages;
    private Map<String, KitDefinition> kits = new LinkedHashMap<>();

    public KitService(JavaPlugin plugin, KitConfigLoader loader, PlayerDataStore store, MessageService messages) {
        this.plugin = plugin;
        this.loader = loader;
        this.store = store;
        this.messages = messages;
        reload();
    }

    public void reload() {
        kits = loader.loadKits();
        plugin.getLogger().info("Loaded kits: " + kits.size());
    }

    public Collection<KitDefinition> getKits() {
        return kits.values();
    }

    public ClaimResult claim(Player player, String id) {
        KitDefinition kit = kits.get(id.toLowerCase(Locale.ROOT));
        if (kit == null) {
            return new ClaimResult(ResultType.NOT_FOUND, null, 0);
        }
        if (!kit.permission().isBlank() && !player.hasPermission(kit.permission())) {
            return new ClaimResult(ResultType.NO_PERMISSION, kit, 0);
        }
        UUID uuid = player.getUniqueId();
        if (kit.oneTime() && store.hasClaimed(uuid, kit.id())) {
            return new ClaimResult(ResultType.ALREADY_CLAIMED, kit, 0);
        }
        long now = Instant.now().getEpochSecond();
        long end = store.getCooldown(uuid, kit.id());
        if (end > now) {
            return new ClaimResult(ResultType.COOLDOWN, kit, end - now);
        }

        give(player, kit);
        if (kit.oneTime()) {
            store.markClaimed(uuid, kit.id());
        }
        if (kit.cooldownSeconds() > 0) {
            store.setCooldown(uuid, kit.id(), now + kit.cooldownSeconds());
        }
        store.save();
        return new ClaimResult(ResultType.SUCCESS, kit, 0);
    }

    public String mapMessage(ClaimResult result) {
        return switch (result.type()) {
            case SUCCESS -> messages.format("claim.success", "&aOdebrano kit: &f%kit%", "%kit%", result.kit().displayName());
            case NOT_FOUND -> messages.get("claim.not-found", "&cNie znaleziono kitu.");
            case NO_PERMISSION -> messages.get("claim.no-permission", "&cBrak uprawnień.");
            case ALREADY_CLAIMED -> messages.get("claim.one-time-used", "&cTen kit już został odebrany.");
            case COOLDOWN -> messages.format("claim.cooldown", "&cPoczekaj &f%seconds%s", "%seconds%", String.valueOf(result.remaining()));
        };
    }

    private void give(Player player, KitDefinition kit) {
        PlayerInventory inv = player.getInventory();
        if (kit.clearInventory()) {
            inv.clear();
        }
        for (var item : kit.items()) {
            inv.addItem(item.clone());
        }
        if (kit.armor().containsKey("helmet")) inv.setHelmet(kit.armor().get("helmet").clone());
        if (kit.armor().containsKey("chestplate")) inv.setChestplate(kit.armor().get("chestplate").clone());
        if (kit.armor().containsKey("leggings")) inv.setLeggings(kit.armor().get("leggings").clone());
        if (kit.armor().containsKey("boots")) inv.setBoots(kit.armor().get("boots").clone());
        player.updateInventory();
    }
}
