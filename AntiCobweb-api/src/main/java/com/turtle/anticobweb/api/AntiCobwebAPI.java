package com.turtle.anticobweb.api;

import java.util.UUID;

/**
 * Public API for AntiCobweb plugin.
 * Other plugins can use this interface to query cobweb tracking state.
 */
public interface AntiCobwebAPI {

    /**
     * Check if a player is currently being tracked for cobweb spam.
     *
     * @param uuid the player's UUID
     * @return true if the player has placed cobwebs being tracked
     */
    boolean isTracked(UUID uuid);

    /**
     * Get the current cobweb count for a player within the time window.
     *
     * @param uuid the player's UUID
     * @return the number of cobwebs placed within the time window
     */
    int getCobwebCount(UUID uuid);

    /**
     * Get the maximum number of cobwebs allowed before punishment.
     *
     * @return the max cobweb threshold
     */
    int getMaxCobwebs();
}
