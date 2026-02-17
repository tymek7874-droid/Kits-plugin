package pl.tymek24.fafikcodekits.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import pl.tymek24.fafikcodekits.FafikCodeKits;

/**
 * Ładuje cooldowny przy wejściu gracza.
 */
public class PlayerJoinListener implements Listener {
    private final FafikCodeKits plugin;

    public PlayerJoinListener(FafikCodeKits plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.getCooldownManager().loadPlayer(event.getPlayer().getUniqueId());
    }
}
