package com.turtle.anticobweb.manager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Location;

/**
 * Tracks cobweb placement per player with a sliding time window.
 * When a player exceeds the max cobwebs within the window, they are flagged as spamming.
 */
public class CobwebManager {

    private final Map<UUID, List<CobwebEntry>> playerCobwebs = new HashMap<>();
    private final int maxCobwebs;
    private final long timeWindowMs;

    public CobwebManager(int maxCobwebs, int timeWindowSeconds) {
        this.maxCobwebs = maxCobwebs;
        this.timeWindowMs = timeWindowSeconds * 1000L;
    }

    /**
     * Track a cobweb placement for a player.
     *
     * @param uuid     the player's UUID
     * @param location the block location where the cobweb was placed
     */
    public void trackCobweb(UUID uuid, Location location) {
        playerCobwebs.computeIfAbsent(uuid, k -> new ArrayList<>())
                .add(new CobwebEntry(System.currentTimeMillis(), location));
    }

    /**
     * Get the number of cobwebs placed by a player within the time window.
     * Automatically cleans expired entries.
     *
     * @param uuid the player's UUID
     * @return the current cobweb count
     */
    public int getCobwebCount(UUID uuid) {
        List<CobwebEntry> entries = playerCobwebs.get(uuid);
        if (entries == null) return 0;
        cleanOldEntries(entries);
        if (entries.isEmpty()) {
            playerCobwebs.remove(uuid);
            return 0;
        }
        return entries.size();
    }

    /**
     * Check if a player is currently spamming cobwebs.
     *
     * @param uuid the player's UUID
     * @return true if count >= maxCobwebs
     */
    public boolean isSpamming(UUID uuid) {
        return getCobwebCount(uuid) >= maxCobwebs;
    }

    /**
     * Get the maximum cobweb threshold.
     *
     * @return max cobwebs before punishment
     */
    public int getMaxCobwebs() {
        return maxCobwebs;
    }

    /**
     * Get all tracked cobweb locations for a player.
     *
     * @param uuid the player's UUID
     * @return list of locations (may be empty)
     */
    public List<Location> getTrackedLocations(UUID uuid) {
        List<CobwebEntry> entries = playerCobwebs.get(uuid);
        if (entries == null) return List.of();
        return entries.stream().map(CobwebEntry::location).toList();
    }

    /**
     * Clear all tracking data for a player (e.g., on quit or after punishment).
     *
     * @param uuid the player's UUID
     */
    public void clearPlayer(UUID uuid) {
        playerCobwebs.remove(uuid);
    }

    /**
     * Remove entries older than the time window.
     */
    private void cleanOldEntries(List<CobwebEntry> entries) {
        long now = System.currentTimeMillis();
        entries.removeIf(entry -> (now - entry.timestamp()) > timeWindowMs);
    }

    /**
     * Internal record for tracking a single cobweb placement.
     */
    private record CobwebEntry(long timestamp, Location location) {
    }
}
