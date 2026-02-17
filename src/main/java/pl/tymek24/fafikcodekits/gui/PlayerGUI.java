package pl.tymek24.fafikcodekits.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import pl.tymek24.fafikcodekits.FafikCodeKits;
import pl.tymek24.fafikcodekits.model.Kit;
import pl.tymek24.fafikcodekits.util.ItemBuilder;
import pl.tymek24.fafikcodekits.util.TimeUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * GUI gracza do wyboru kitów.
 */
public class PlayerGUI {
    public static final String TITLE = "§8Wybór Kitów";
    private final FafikCodeKits plugin;

    public PlayerGUI(FafikCodeKits plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        int size = 54;
        Inventory inv = Bukkit.createInventory(null, size, TITLE);
        int slot = 0;
        for (Kit kit : plugin.getKitManager().getKits()) {
            if (slot >= size) break;
            long remain = plugin.getCooldownManager().getRemaining(player.getUniqueId(), kit.getId());
            boolean can = plugin.getCooldownManager().canClaim(player, kit);
            List<String> lore = new ArrayList<>();
            lore.add("&7Status: " + (can ? "&aDostępny" : "&cNiedostępny"));
            lore.add("&7Cooldown: &e" + TimeUtil.formatDuration(remain));
            lore.add("&7Shift+Klik: &bPodgląd");
            lore.add("&7Klik: &aOdbierz");
            ItemStack icon = new ItemBuilder(kit.getIcon())
                    .name("&6" + kit.getDisplayName())
                    .lore(lore)
                    .build();
            inv.setItem(slot++, icon);
        }
        player.openInventory(inv);
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1f, 1f);
    }

    public void openPreview(Player player, Kit kit) {
        Inventory inv = Bukkit.createInventory(null, 54, "§8Preview: " + kit.getDisplayName());
        int slot = 0;
        for (ItemStack item : kit.getItems()) {
            if (slot < inv.getSize()) inv.setItem(slot++, item);
        }
        if (slot == 0) inv.setItem(22, new ItemBuilder(Material.BARRIER).name("&cBrak itemów w kicie").build());
        player.openInventory(inv);
    }
}
