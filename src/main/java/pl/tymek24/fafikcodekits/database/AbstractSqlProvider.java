package pl.tymek24.fafikcodekits.database;

import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Wspólna logika SQL dla MySQL/SQLite.
 */
public abstract class AbstractSqlProvider implements DatabaseProvider {
    protected final HikariDataSource dataSource;
    protected final Executor executor;

    protected AbstractSqlProvider(HikariDataSource dataSource, Executor executor) {
        this.dataSource = dataSource;
        this.executor = executor;
    }

    @Override
    public CompletableFuture<Void> close() {
        return CompletableFuture.runAsync(dataSource::close, executor);
    }

    @Override
    public CompletableFuture<Map<String, CooldownRecord>> loadPlayerData(UUID playerId) {
        return CompletableFuture.supplyAsync(() -> {
            Map<String, CooldownRecord> result = new HashMap<>();
            String sql = "SELECT kit_id, next_claim_at, used_count FROM kit_cooldowns WHERE player_uuid = ?";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, playerId.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        result.put(rs.getString("kit_id"), new CooldownRecord(rs.getLong("next_claim_at"), rs.getInt("used_count")));
                    }
                }
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
            return result;
        }, executor);
    }

    @Override
    public CompletableFuture<Void> saveCooldown(UUID playerId, String kitId, long nextClaimAt, int usedCount) {
        return CompletableFuture.runAsync(() -> {
            String sql = "INSERT INTO kit_cooldowns(player_uuid, kit_id, next_claim_at, used_count) VALUES(?,?,?,?) " +
                    "ON CONFLICT(player_uuid, kit_id) DO UPDATE SET next_claim_at=excluded.next_claim_at, used_count=excluded.used_count";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, playerId.toString());
                ps.setString(2, kitId.toLowerCase());
                ps.setLong(3, nextClaimAt);
                ps.setInt(4, usedCount);
                ps.executeUpdate();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        }, executor);
    }

    @Override
    public CompletableFuture<Void> resetCooldown(UUID playerId, String kitId) {
        return CompletableFuture.runAsync(() -> {
            String sql = "DELETE FROM kit_cooldowns WHERE player_uuid = ? AND kit_id = ?";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, playerId.toString());
                ps.setString(2, kitId.toLowerCase());
                ps.executeUpdate();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        }, executor);
    }

    @Override
    public CompletableFuture<Void> resetAllForKit(String kitId) {
        return CompletableFuture.runAsync(() -> {
            String sql = "DELETE FROM kit_cooldowns WHERE kit_id = ?";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, kitId.toLowerCase());
                ps.executeUpdate();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        }, executor);
    }
}
