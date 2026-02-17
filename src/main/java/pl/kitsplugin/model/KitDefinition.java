package pl.kitsplugin.model;

import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;

public record KitDefinition(
        String id,
        String displayName,
        String permission,
        long cooldownSeconds,
        boolean oneTime,
        boolean clearInventory,
        List<ItemStack> items,
        Map<String, ItemStack> armor
) {
}
