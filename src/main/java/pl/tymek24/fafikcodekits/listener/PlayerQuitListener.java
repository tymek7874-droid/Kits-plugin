package pl.tymek24.fafikcodekits.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import pl.tymek24.fafikcodekits.FafikCodeKits;

/**
 * Czyści cache cooldownów po wyjściu.
 */
public class PlayerQuitListener implements Listener {
    private final FafikCodeKits plugin;

    public PlayerQuitListener(FafikCodeKits plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getCooldownManager().unloadPlayer(event.getPlayer().getUniqueId());
    }
}
