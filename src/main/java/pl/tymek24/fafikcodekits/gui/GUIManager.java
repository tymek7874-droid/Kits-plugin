package pl.tymek24.fafikcodekits.gui;

import org.bukkit.entity.Player;
import pl.tymek24.fafikcodekits.FafikCodeKits;

/**
 * Fasada do otwierania GUI.
 */
public class GUIManager {
    private final PlayerGUI playerGUI;
    private final AdminGUI adminGUI;

    public GUIManager(FafikCodeKits plugin) {
        this.playerGUI = new PlayerGUI(plugin);
        this.adminGUI = new AdminGUI(plugin);
    }

    public void openPlayer(Player player) {
        playerGUI.open(player);
    }

    public void openAdmin(Player player) {
        adminGUI.open(player);
    }

    public PlayerGUI getPlayerGUI() {
        return playerGUI;
    }

    public AdminGUI getAdminGUI() {
        return adminGUI;
    }
}
