package com.turtle.anticobweb.manager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Location;

/**
 * Manages wand mode and position selections for region creation.
 */
public class WandManager {

    private final Map<UUID, Location> pos1 = new HashMap<>();
    private final Map<UUID, Location> pos2 = new HashMap<>();
    private final Map<UUID, Boolean> wandMode = new HashMap<>();

    /**
     * Enable wand mode for a player.
     *
     * @param uuid the player's UUID
     */
    public void enableWand(UUID uuid) {
        wandMode.put(uuid, true);
    }

    /**
     * Disable wand mode and clear selections for a player.
     *
     * @param uuid the player's UUID
     */
    public void disableWand(UUID uuid) {
        wandMode.remove(uuid);
        pos1.remove(uuid);
        pos2.remove(uuid);
    }

    /**
     * Check if a player has wand mode enabled.
     *
     * @param uuid the player's UUID
     * @return true if wand mode is active
     */
    public boolean hasWand(UUID uuid) {
        return wandMode.getOrDefault(uuid, false);
    }

    /**
     * Set position 1 for a player.
     *
     * @param uuid     the player's UUID
     * @param location the block location
     */
    public void setPos1(UUID uuid, Location location) {
        pos1.put(uuid, location.clone());
    }

    /**
     * Set position 2 for a player.
     *
     * @param uuid     the player's UUID
     * @param location the block location
     */
    public void setPos2(UUID uuid, Location location) {
        pos2.put(uuid, location.clone());
    }

    /**
     * Get position 1 for a player.
     *
     * @param uuid the player's UUID
     * @return the location or null if not set
     */
    public Location getPos1(UUID uuid) {
        return pos1.get(uuid);
    }

    /**
     * Get position 2 for a player.
     *
     * @param uuid the player's UUID
     * @return the location or null if not set
     */
    public Location getPos2(UUID uuid) {
        return pos2.get(uuid);
    }

    /**
     * Check if both positions are set for a player.
     *
     * @param uuid the player's UUID
     * @return true if both pos1 and pos2 are set
     */
    public boolean hasBothPositions(UUID uuid) {
        return pos1.containsKey(uuid) && pos2.containsKey(uuid);
    }

    /**
     * Clean up data when a player leaves.
     *
     * @param uuid the player's UUID
     */
    public void cleanup(UUID uuid) {
        disableWand(uuid);
    }
}
