package pl.tymek24.fafikcodekits.database;

import org.bukkit.configuration.file.FileConfiguration;
import pl.tymek24.fafikcodekits.FafikCodeKits;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Manager bazy danych z fallbackiem MySQL -> SQLite.
 */
public class DatabaseManager {
    private final FafikCodeKits plugin;
    private final ExecutorService dbExecutor;
    private DatabaseProvider provider;

    public DatabaseManager(FafikCodeKits plugin) {
        this.plugin = plugin;
        this.dbExecutor = Executors.newFixedThreadPool(2);
    }

    public CompletableFuture<Void> init() {
        FileConfiguration cfg = plugin.getConfig();
        String backend = cfg.getString("database.type", "sqlite").toLowerCase();
        if (backend.equals("mysql")) {
            provider = new MySQLProvider(
                    cfg.getString("database.mysql.host", "localhost"),
                    cfg.getInt("database.mysql.port", 3306),
                    cfg.getString("database.mysql.database", "minecraft"),
                    cfg.getString("database.mysql.user", "root"),
                    cfg.getString("database.mysql.password", ""),
                    dbExecutor
            );
            return provider.init().exceptionallyCompose(ex -> {
                plugin.getLogger().warning("MySQL niedostępny, fallback na SQLite: " + ex.getMessage());
                provider = new SQLiteProvider(plugin.getDataFolder(), dbExecutor);
                return provider.init();
            });
        }

        provider = new SQLiteProvider(plugin.getDataFolder(), dbExecutor);
        return provider.init();
    }

    public CompletableFuture<Map<String, DatabaseProvider.CooldownRecord>> loadPlayerData(UUID uuid) {
        return provider.loadPlayerData(uuid);
    }

    public CompletableFuture<Void> saveCooldown(UUID uuid, String kitId, long next, int usedCount) {
        return provider.saveCooldown(uuid, kitId, next, usedCount);
    }

    public CompletableFuture<Void> resetCooldown(UUID uuid, String kitId) {
        return provider.resetCooldown(uuid, kitId);
    }

    public CompletableFuture<Void> resetAllForKit(String kitId) {
        return provider.resetAllForKit(kitId);
    }

    public CompletableFuture<Void> close() {
        return provider == null ? CompletableFuture.completedFuture(null) : provider.close().whenComplete((v, t) -> dbExecutor.shutdownNow());
    }
}
