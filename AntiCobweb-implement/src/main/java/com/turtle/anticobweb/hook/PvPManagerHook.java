package com.turtle.anticobweb.hook;

import java.lang.reflect.Method;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Reflection-based hook into PvPManager plugin.
 * Supports both old (PvPlayer) and new (CombatPlayer) class names.
 * No compile-time dependency on PvPManager required.
 */
public class PvPManagerHook {

    private boolean available;
    private Method getPlayerMethod;
    private Method isInCombatMethod;

    public PvPManagerHook(JavaPlugin plugin) {
        try {
            Plugin pvpManager = plugin.getServer().getPluginManager().getPlugin("PvPManager");
            if (pvpManager == null || !pvpManager.isEnabled()) {
                plugin.getLogger().warning("PvPManager not found! Cobweb spam will be checked without PvP combat requirement.");
                return;
            }

            Class<?> playerClass = findPlayerClass();
            if (playerClass != null) {
                getPlayerMethod = playerClass.getMethod("get", Player.class);
                isInCombatMethod = playerClass.getMethod("isInCombat");
                available = true;
                plugin.getLogger().info("Hooked into PvPManager successfully!");
            } else {
                plugin.getLogger().warning("Could not find PvPManager player class! PvP combat check disabled.");
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to hook into PvPManager: " + e.getMessage());
        }
    }

    /**
     * Try to find the PvPManager player class.
     * Checks multiple known class names for version compatibility.
     *
     * @return the Class object, or null if not found
     */
    private Class<?> findPlayerClass() {
        String[] classNames = {
                "me.chancesd.pvpmanager.player.CombatPlayer",     // v4+ (latest)
                "me.chancesd.pvpmanager.player.noncombat.PvPlayer", // v4 alternate
                "me.NoChance.PvPManager.PvPlayer"                   // v3 and older
        };

        for (String className : classNames) {
            try {
                return Class.forName(className);
            } catch (ClassNotFoundException ignored) {
                // Try next class name
            }
        }
        return null;
    }

    /**
     * Check if PvPManager hook is available.
     *
     * @return true if PvPManager was found and hooked successfully
     */
    public boolean isAvailable() {
        return available;
    }

    /**
     * Check if a player is currently in PvP combat.
     * Returns false if PvPManager is not available (allows cobweb check to proceed without PvP requirement).
     *
     * @param player the player to check
     * @return true if the player is in PvP combat, false if not or PvPManager unavailable
     */
    public boolean isInCombat(Player player) {
        if (!available) return false;
        try {
            Object pvPlayer = getPlayerMethod.invoke(null, player);
            if (pvPlayer == null) return false;
            return (boolean) isInCombatMethod.invoke(pvPlayer);
        } catch (Exception e) {
            return false;
        }
    }
}
