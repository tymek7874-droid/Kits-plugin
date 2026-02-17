package pl.tymek24.fafikcodekits.database;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Abstrakcja backendu bazy danych.
 */
public interface DatabaseProvider {
    CompletableFuture<Void> init();
    CompletableFuture<Void> close();
    CompletableFuture<Map<String, CooldownRecord>> loadPlayerData(UUID playerId);
    CompletableFuture<Void> saveCooldown(UUID playerId, String kitId, long nextClaimAt, int usedCount);
    CompletableFuture<Void> resetCooldown(UUID playerId, String kitId);
    CompletableFuture<Void> resetAllForKit(String kitId);

    record CooldownRecord(long nextClaimAt, int usedCount) {}
}
