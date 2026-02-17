package pl.tymek24.fafikcodekits.integration;

import org.bukkit.Bukkit;

/**
 * Soft-hook do Vault (opcjonalny).
 */
public final class VaultHook {
    private VaultHook() {}

    public static boolean isVaultAvailable() {
        return Bukkit.getPluginManager().getPlugin("Vault") != null;
    }
}
