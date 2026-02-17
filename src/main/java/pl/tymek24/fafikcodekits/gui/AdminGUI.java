package pl.tymek24.fafikcodekits.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import pl.tymek24.fafikcodekits.FafikCodeKits;
import pl.tymek24.fafikcodekits.model.Kit;
import pl.tymek24.fafikcodekits.util.ItemBuilder;

import java.util.List;

/**
 * GUI admina do podstawowej edycji kitów.
 */
public class AdminGUI {
    public static final String TITLE = "§4Admin Kits";
    private final FafikCodeKits plugin;

    public AdminGUI(FafikCodeKits plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, TITLE);
        int slot = 0;
        for (Kit kit : plugin.getKitManager().getKits()) {
            if (slot >= 45) break;
            ItemStack item = new ItemBuilder(kit.getIcon())
                    .name("&c" + kit.getDisplayName())
                    .lore(List.of(
                            "&7" + kit.buildAdminSummary(),
                            "&eLPM: Test kitów",
                            "&6PPM: Usuń kit",
                            "&bShift+LPM: Ustaw ikonę z ręki"
                    )).build();
            inv.setItem(slot++, item);
        }
        inv.setItem(49, new ItemBuilder(Material.EMERALD_BLOCK).name("&aStwórz kit z itemu w ręce").build());
        player.openInventory(inv);
    }
}
