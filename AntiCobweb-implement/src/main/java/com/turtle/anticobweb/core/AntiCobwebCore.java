package com.turtle.anticobweb.core;

import java.util.List;

import com.turtle.anticobweb.command.AntiCobwebCommand;
import com.turtle.anticobweb.hook.PvPManagerHook;
import com.turtle.anticobweb.listener.CobwebListener;
import com.turtle.anticobweb.listener.DeathListener;
import com.turtle.anticobweb.listener.WandListener;
import com.turtle.anticobweb.manager.CobwebManager;
import com.turtle.anticobweb.manager.WandManager;
import com.turtle.anticobweb.region.RegionManager;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;

import lombok.Getter;

@Getter
public class AntiCobwebCore {

    private final JavaPlugin plugin;
    private CobwebManager cobwebManager;
    private RegionManager regionManager;
    private WandManager wandManager;
    private PvPManagerHook pvpManagerHook;
    private DeathListener deathListener;

    private boolean debug;
    private boolean keepInventory;
    private boolean removeCobwebs;
    private boolean requirePvpCombat;
    private String warningMessage;
    private String punishedMessage;
    private String alertMessage;

    public AntiCobwebCore(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void onEnable() {
        // Save default config
        plugin.saveDefaultConfig();
        loadConfig();

        // Initialize managers
        wandManager = new WandManager();

        // Initialize PVPManager hook
        pvpManagerHook = new PvPManagerHook(plugin);

        // Register listeners
        deathListener = new DeathListener();
        plugin.getServer().getPluginManager().registerEvents(new CobwebListener(this), plugin);
        plugin.getServer().getPluginManager().registerEvents(new WandListener(this), plugin);
        plugin.getServer().getPluginManager().registerEvents(deathListener, plugin);

        // Register command + tab completer
        AntiCobwebCommand commandHandler = new AntiCobwebCommand(this);
        if (plugin.getCommand("anticobweb") != null) {
            plugin.getCommand("anticobweb").setExecutor(commandHandler);
            plugin.getCommand("anticobweb").setTabCompleter(commandHandler);
        }

        plugin.getLogger().info("AntiCobweb has been enabled!");
    }

    public void onDisable() {
        // Unregister all listeners (PlugMan compatibility)
        HandlerList.unregisterAll(plugin);

        // Cancel all scheduled tasks
        Bukkit.getScheduler().cancelTasks(plugin);

        // Clear wand data for all online players
        if (wandManager != null) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                wandManager.cleanup(player.getUniqueId());
            }
        }

        // Clear cobweb tracking
        if (cobwebManager != null) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                cobwebManager.clearPlayer(player.getUniqueId());
            }
        }

        // Unregister command executors
        if (plugin.getCommand("anticobweb") != null) {
            plugin.getCommand("anticobweb").setExecutor(null);
            plugin.getCommand("anticobweb").setTabCompleter(null);
        }

        // Null out references
        cobwebManager = null;
        regionManager = null;
        wandManager = null;
        pvpManagerHook = null;
        deathListener = null;

        plugin.getLogger().info("AntiCobweb has been disabled!");
    }

    /**
     * Load or reload configuration values.
     */
    public void loadConfig() {
        plugin.reloadConfig();

        debug = plugin.getConfig().getBoolean("debug", false);
        keepInventory = plugin.getConfig().getBoolean("keep-inventory", true);
        removeCobwebs = plugin.getConfig().getBoolean("remove-cobwebs", true);
        requirePvpCombat = plugin.getConfig().getBoolean("require-pvp-combat", false);

        int maxCobwebs = plugin.getConfig().getInt("max-cobwebs", 5);
        int timeWindow = plugin.getConfig().getInt("time-window", 10);

        cobwebManager = new CobwebManager(maxCobwebs, timeWindow);

        regionManager = new RegionManager();
        regionManager.loadRegions(plugin.getConfig());

        warningMessage = plugin.getConfig().getString("messages.warning",
                "&e&l⚠ &cBạn đang spam cobweb! Còn {remaining} lần nữa sẽ bị phạt.");
        punishedMessage = plugin.getConfig().getString("messages.punished",
                "&c&l✖ &cBạn đã bị phạt vì đặt cobweb!");
        alertMessage = plugin.getConfig().getString("messages.alert",
                "&c&l⚠ &f{player} &cđã bị kick vì đặt cobweb trong &f{world}&c!");

        if (debug) {
            plugin.getLogger().info("[Debug] Config loaded: max-cobwebs=" + maxCobwebs
                    + ", time-window=" + timeWindow + "s, regions=" + regionManager.getRegions().size());
        }
    }

    /**
     * Punish a player for cobweb spam.
     * Removes tracked cobwebs, kills the player, and optionally keeps their inventory.
     *
     * @param player the player to punish
     */
    public void punishPlayer(Player player) {
        // Send punishment message
        player.sendMessage(colorize(punishedMessage));

        // Remove all tracked cobwebs (Folia-safe via RegionScheduler)
        if (removeCobwebs) {
            List<Location> locations = cobwebManager.getTrackedLocations(player.getUniqueId());
            for (Location loc : locations) {
                Bukkit.getRegionScheduler().run(plugin, loc, task -> {
                    Block block = loc.getBlock();
                    if (block.getType() == Material.COBWEB) {
                        block.setType(Material.AIR);
                    }
                });
            }
        }

        // Clear cobweb tracking data
        cobwebManager.clearPlayer(player.getUniqueId());

        // Mark player for keep-inventory on next death
        if (keepInventory) {
            deathListener.markKeepInventory(player.getUniqueId());
        }

        // Kill player (Folia-safe via EntityScheduler)
        player.getScheduler().run(plugin, task -> {
            player.setHealth(0);
        }, null);

        if (debug) {
            plugin.getLogger().info("[Debug] Punished " + player.getName() + " for cobweb spam in PvP");
        }
    }

    /**
     * Translate color codes in a message string.
     *
     * @param message the raw message with & color codes
     * @return the colorized message
     */
    public String colorize(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }
}
