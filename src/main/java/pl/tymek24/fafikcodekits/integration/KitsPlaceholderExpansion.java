package pl.tymek24.fafikcodekits.integration;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import pl.tymek24.fafikcodekits.FafikCodeKits;
import pl.tymek24.fafikcodekits.util.TimeUtil;

/**
 * PlaceholderAPI: %fafikcode_kits_*%
 */
public class KitsPlaceholderExpansion extends PlaceholderExpansion {
    private final FafikCodeKits plugin;

    public KitsPlaceholderExpansion(FafikCodeKits plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "fafikcode_kits";
    }

    @Override
    public @NotNull String getAuthor() {
        return "TYMEK24";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null) return "";
        if (params.startsWith("cooldown_")) {
            String kit = params.substring("cooldown_".length());
            return TimeUtil.formatDuration(plugin.getCooldownManager().getRemaining(player.getUniqueId(), kit));
        }
        if (params.startsWith("available_")) {
            String kit = params.substring("available_".length());
            boolean available = plugin.getCooldownManager().getRemaining(player.getUniqueId(), kit) <= 0;
            return available ? "true" : "false";
        }
        if (params.startsWith("used_")) {
            String kit = params.substring("used_".length());
            return String.valueOf(plugin.getCooldownManager().getUsed(player.getUniqueId(), kit));
        }
        return "";
    }
}
