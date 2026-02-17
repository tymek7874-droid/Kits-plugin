package pl.tymek24.fafikcodekits;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import pl.tymek24.fafikcodekits.command.CommandManager;
import pl.tymek24.fafikcodekits.database.DatabaseManager;
import pl.tymek24.fafikcodekits.gui.GUIManager;
import pl.tymek24.fafikcodekits.integration.KitsPlaceholderExpansion;
import pl.tymek24.fafikcodekits.integration.VaultHook;
import pl.tymek24.fafikcodekits.listener.InventoryClickListener;
import pl.tymek24.fafikcodekits.listener.PlayerJoinListener;
import pl.tymek24.fafikcodekits.listener.PlayerQuitListener;
import pl.tymek24.fafikcodekits.model.Kit;
import pl.tymek24.fafikcodekits.service.CooldownManager;
import pl.tymek24.fafikcodekits.service.KitManager;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Main class pluginu fafikcode-kits.
 */
public class FafikCodeKits extends JavaPlugin {
    private DatabaseManager databaseManager;
    private KitManager kitManager;
    private CooldownManager cooldownManager;
    private GUIManager guiManager;
    private FileConfiguration messages;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResourceIfMissing("kits.yml");
        saveResourceIfMissing("messages.yml");
        loadMessages();

        databaseManager = new DatabaseManager(this);
        databaseManager.init().join();

        kitManager = new KitManager(this);
        kitManager.load();

        cooldownManager = new CooldownManager(databaseManager);
        guiManager = new GUIManager(this);

        Bukkit.getPluginManager().registerEvents(new InventoryClickListener(this), this);
        Bukkit.getPluginManager().registerEvents(new PlayerJoinListener(this), this);
        Bukkit.getPluginManager().registerEvents(new PlayerQuitListener(this), this);

        new CommandManager(this);

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            new KitsPlaceholderExpansion(this).register();
            getLogger().info("Hook PlaceholderAPI aktywny.");
        }
        getLogger().info("Vault integration: " + (VaultHook.isVaultAvailable() ? "ON" : "OFF"));
    }

    @Override
    public void onDisable() {
        if (kitManager != null) kitManager.save();
        if (databaseManager != null) databaseManager.close().join();
    }

    public void reloadPlugin() {
        reloadConfig();
        loadMessages();
        kitManager.load();
    }

    public void giveKit(Player player, Kit kit, boolean bypassCooldown) {
        if (!player.hasPermission("fafikcode.kits.use") && !bypassCooldown) {
            player.sendMessage(msg("no-permission"));
            return;
        }
        if (!player.hasPermission(kit.getPermission()) && !bypassCooldown) {
            player.sendMessage(msg("no-kit-permission").replace("{kit}", kit.getDisplayName()));
            return;
        }
        if (!bypassCooldown && !cooldownManager.canClaim(player, kit)) {
            player.sendMessage(msg("cooldown"));
            return;
        }
        if (!hasInventorySpace(player, kit.getItems())) {
            player.sendMessage(msg("inventory-full"));
            return;
        }
        for (ItemStack item : kit.getItems()) {
            player.getInventory().addItem(item.clone());
        }
        if (!bypassCooldown) cooldownManager.recordClaim(player.getUniqueId(), kit);
        player.sendMessage(msg("kit-received").replace("{kit}", kit.getDisplayName()));
    }

    public void createKitFromHand(Player player) {
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand.getType().isAir()) {
            player.sendMessage("§cTrzymaj item w ręce.");
            return;
        }
        String id = "kit_" + System.currentTimeMillis();
        Kit kit = new Kit(id);
        kit.setDisplayName("Nowy Kit " + id.substring(Math.max(0, id.length() - 4)));
        kit.setIcon(hand);
        List<ItemStack> items = new ArrayList<>();
        for (ItemStack stack : player.getInventory().getContents()) {
            if (stack != null && stack.getType() != Material.AIR) items.add(stack.clone());
        }
        kit.setItems(items);
        kitManager.upsert(kit);
        kitManager.save();
        player.sendMessage("§aStworzono kit " + id);
    }

    private boolean hasInventorySpace(Player player, List<ItemStack> items) {
        int empty = 0;
        for (ItemStack content : player.getInventory().getStorageContents()) {
            if (content == null || content.getType() == Material.AIR) empty++;
        }
        return empty >= Math.min(items.size(), 36);
    }

    private void saveResourceIfMissing(String name) {
        File file = new File(getDataFolder(), name);
        if (!file.exists()) saveResource(name, false);
    }

    private void loadMessages() {
        messages = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "messages.yml"));
    }

    public String msg(String path) {
        return messages.getString("messages." + path, "§cMissing message: " + path);
    }

    public DatabaseManager getDatabaseManager() { return databaseManager; }
    public KitManager getKitManager() { return kitManager; }
    public CooldownManager getCooldownManager() { return cooldownManager; }
    public GUIManager getGuiManager() { return guiManager; }
}
