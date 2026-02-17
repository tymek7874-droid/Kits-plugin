package pl.tymek24.fafikcodekits.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Provider MySQL.
 */
public class MySQLProvider extends AbstractSqlProvider {

    public MySQLProvider(String host, int port, String database, String user, String password, Executor executor) {
        super(buildSource(host, port, database, user, password), executor);
    }

    private static HikariDataSource buildSource(String host, int port, String database, String user, String password) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + database + "?useSSL=false&allowPublicKeyRetrieval=true");
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(10);
        config.setPoolName("fafikcode-kits-mysql");
        return new HikariDataSource(config);
    }

    @Override
    public CompletableFuture<Void> init() {
        return CompletableFuture.runAsync(() -> {
            String sql = "CREATE TABLE IF NOT EXISTS kit_cooldowns (" +
                    "player_uuid VARCHAR(36) NOT NULL," +
                    "kit_id VARCHAR(64) NOT NULL," +
                    "next_claim_at BIGINT NOT NULL," +
                    "used_count INT NOT NULL," +
                    "PRIMARY KEY(player_uuid, kit_id))";
            try (Connection connection = dataSource.getConnection(); Statement st = connection.createStatement()) {
                st.executeUpdate(sql);
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        }, executor);
    }

    @Override
    public CompletableFuture<Void> saveCooldown(UUID playerId, String kitId, long nextClaimAt, int usedCount) {
        return CompletableFuture.runAsync(() -> {
            String sql = "INSERT INTO kit_cooldowns(player_uuid, kit_id, next_claim_at, used_count) VALUES(?,?,?,?) " +
                    "ON DUPLICATE KEY UPDATE next_claim_at = VALUES(next_claim_at), used_count = VALUES(used_count)";
            try (Connection connection = dataSource.getConnection(); PreparedStatement ps = connection.prepareStatement(sql)) {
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
}
