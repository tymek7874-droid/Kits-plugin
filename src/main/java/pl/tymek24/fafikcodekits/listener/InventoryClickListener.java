package pl.tymek24.fafikcodekits.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import pl.tymek24.fafikcodekits.FafikCodeKits;
import pl.tymek24.fafikcodekits.gui.AdminGUI;
import pl.tymek24.fafikcodekits.gui.PlayerGUI;
import pl.tymek24.fafikcodekits.model.Kit;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Obsługa kliknięć GUI + anty-spam.
 */
public class InventoryClickListener implements Listener {
    private final FafikCodeKits plugin;
    private final Map<UUID, Long> antiSpam = new HashMap<>();

    public InventoryClickListener(FafikCodeKits plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        String title = event.getView().getTitle();
        if (!title.equals(PlayerGUI.TITLE) && !title.equals(AdminGUI.TITLE)) return;
        event.setCancelled(true);
        if (isSpam(player.getUniqueId())) return;

        ItemStack item = event.getCurrentItem();
        if (item == null || !item.hasItemMeta()) return;

        if (title.equals(PlayerGUI.TITLE)) {
            int slot = event.getRawSlot();
            Optional<Kit> opt = plugin.getKitManager().getKits().stream().skip(slot).findFirst();
            if (opt.isEmpty()) return;
            Kit kit = opt.get();
            if (event.isShiftClick()) {
                plugin.getGuiManager().getPlayerGUI().openPreview(player, kit);
                return;
            }
            plugin.giveKit(player, kit, false);
        } else {
            if (!player.hasPermission("fafikcode.kits.admin")) return;
            int slot = event.getRawSlot();
            if (slot == 49) {
                plugin.createKitFromHand(player);
                plugin.getGuiManager().openAdmin(player);
                return;
            }
            Optional<Kit> opt = plugin.getKitManager().getKits().stream().skip(slot).findFirst();
            if (opt.isEmpty()) return;
            Kit kit = opt.get();
            if (event.isLeftClick() && !event.isShiftClick()) {
                plugin.giveKit(player, kit, true);
            } else if (event.isRightClick()) {
                plugin.getKitManager().remove(kit.getId());
                plugin.getKitManager().save();
            } else if (event.isShiftClick()) {
                ItemStack hand = player.getInventory().getItemInMainHand();
                if (hand.getType().isAir()) return;
                kit.setIcon(hand);
                plugin.getKitManager().save();
            }
            plugin.getGuiManager().openAdmin(player);
        }
    }

    private boolean isSpam(UUID uuid) {
        long now = System.currentTimeMillis();
        long prev = antiSpam.getOrDefault(uuid, 0L);
        antiSpam.put(uuid, now);
        return now - prev < 200;
    }
}
