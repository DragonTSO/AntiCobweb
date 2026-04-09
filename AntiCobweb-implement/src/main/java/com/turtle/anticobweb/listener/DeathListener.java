package com.turtle.anticobweb.listener;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Handles keep-inventory logic when a player is killed as punishment.
 * Uses a thread-safe set to mark players for keep-inventory on their next death.
 */
public class DeathListener implements Listener {

    private final Set<UUID> keepInventoryPlayers = Collections.synchronizedSet(new HashSet<>());

    /**
     * Mark a player to keep their inventory on their next death.
     *
     * @param uuid the player's UUID
     */
    public void markKeepInventory(UUID uuid) {
        keepInventoryPlayers.add(uuid);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        UUID uuid = event.getEntity().getUniqueId();
        if (keepInventoryPlayers.remove(uuid)) {
            event.setKeepInventory(true);
            event.setKeepLevel(true);
            event.getDrops().clear();
            event.setDroppedExp(0);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        // Clean up if player disconnects before dying
        keepInventoryPlayers.remove(event.getPlayer().getUniqueId());
    }
}
