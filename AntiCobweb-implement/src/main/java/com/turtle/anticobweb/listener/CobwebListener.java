package com.turtle.anticobweb.listener;

import com.turtle.anticobweb.core.AntiCobwebCore;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Listens for cobweb placement events.
 * Players who place cobweb in monitored regions are kicked immediately.
 */
public class CobwebListener implements Listener {

    private final AntiCobwebCore core;

    public CobwebListener(AntiCobwebCore core) {
        this.core = core;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        // Only care about cobweb placement
        if (event.getBlock().getType() != Material.COBWEB) return;

        Player player = event.getPlayer();

        // Skip players with bypass permission
        if (player.hasPermission("anticobweb.bypass")) {
            if (core.isDebug()) {
                core.getPlugin().getLogger().info("[Debug] [CobwebBlock] SKIPPED (bypass) for " + player.getName());
            }
            return;
        }

        // Check if player is in a monitored region
        if (!core.getRegionManager().isInRegion(event.getBlockPlaced().getLocation())) {
            if (core.isDebug()) {
                core.getPlugin().getLogger().info("[Debug] [CobwebBlock] SKIPPED (not in region) for " + player.getName());
            }
            return;
        }

        // Check if PvP combat is required
        if (core.isRequirePvpCombat()) {
            if (!core.getPvpManagerHook().isInCombat(player)) {
                if (core.isDebug()) {
                    core.getPlugin().getLogger().info("[Debug] [CobwebBlock] SKIPPED (not in combat) for " + player.getName());
                }
                return;
            }
        }

        // Cancel the placement immediately
        event.setCancelled(true);

        core.getPlugin().getLogger().info("[CobwebBlock] " + player.getName() + " tried to place cobweb → kicking.");

        // Kick the player with message
        Component kickMessage = LegacyComponentSerializer.legacyAmpersand()
                .deserialize(core.getPunishedMessage());
        player.kick(kickMessage);

        // Alert all admins online
        String alertMsg = core.getAlertMessage()
                .replace("{player}", player.getName())
                .replace("{world}", player.getWorld().getName());
        Component alertComponent = LegacyComponentSerializer.legacyAmpersand()
                .deserialize(alertMsg);

        for (Player admin : Bukkit.getOnlinePlayers()) {
            if (admin.hasPermission("anticobweb.alert")) {
                admin.sendMessage(alertComponent);
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        // Clean up tracking data when player disconnects
        core.getCobwebManager().clearPlayer(event.getPlayer().getUniqueId());
    }
}
