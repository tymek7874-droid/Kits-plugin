package pl.tymek24.fafikcodekits.service;

import org.bukkit.entity.Player;
import pl.tymek24.fafikcodekits.database.DatabaseManager;
import pl.tymek24.fafikcodekits.database.DatabaseProvider;
import pl.tymek24.fafikcodekits.model.Kit;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Przechowuje cache cooldownów i użyć kitów.
 */
public class CooldownManager {
    private final DatabaseManager databaseManager;
    private final Map<UUID, Map<String, DatabaseProvider.CooldownRecord>> cache = new ConcurrentHashMap<>();

    public CooldownManager(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public void loadPlayer(UUID uuid) {
        databaseManager.loadPlayerData(uuid).thenAccept(map -> cache.put(uuid, new ConcurrentHashMap<>(map)));
    }

    public void unloadPlayer(UUID uuid) {
        cache.remove(uuid);
    }

    public long getRemaining(UUID uuid, String kitId) {
        DatabaseProvider.CooldownRecord rec = cache.getOrDefault(uuid, Map.of()).get(kitId.toLowerCase());
        if (rec == null) return 0;
        long now = Instant.now().getEpochSecond();
        return Math.max(0, rec.nextClaimAt() - now);
    }

    public int getUsed(UUID uuid, String kitId) {
        DatabaseProvider.CooldownRecord rec = cache.getOrDefault(uuid, Map.of()).get(kitId.toLowerCase());
        return rec == null ? 0 : rec.usedCount();
    }

    public boolean canClaim(Player player, Kit kit) {
        if (kit.isOneTime() && getUsed(player.getUniqueId(), kit.getId()) > 0) {
            return false;
        }
        return getRemaining(player.getUniqueId(), kit.getId()) <= 0;
    }

    public void recordClaim(UUID uuid, Kit kit) {
        long next = Instant.now().getEpochSecond() + kit.getCooldownSeconds();
        int used = getUsed(uuid, kit.getId()) + 1;
        cache.computeIfAbsent(uuid, v -> new ConcurrentHashMap<>())
                .put(kit.getId(), new DatabaseProvider.CooldownRecord(next, used));
        databaseManager.saveCooldown(uuid, kit.getId(), next, used);
    }

    public void reset(UUID uuid, String kitId) {
        cache.computeIfAbsent(uuid, v -> new ConcurrentHashMap<>()).remove(kitId.toLowerCase());
        databaseManager.resetCooldown(uuid, kitId);
    }
}
