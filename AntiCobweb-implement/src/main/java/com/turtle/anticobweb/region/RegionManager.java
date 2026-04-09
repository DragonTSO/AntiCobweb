package com.turtle.anticobweb.region;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import lombok.Getter;

/**
 * Manages coordinate-based cuboid regions where cobweb spam detection is active.
 * If no regions are defined, detection applies everywhere.
 */
@Getter
public class RegionManager {

    private final List<CuboidRegion> regions = new ArrayList<>();

    /**
     * Load regions from the plugin configuration.
     *
     * @param config the FileConfiguration to load from
     */
    public void loadRegions(FileConfiguration config) {
        regions.clear();
        ConfigurationSection section = config.getConfigurationSection("regions");
        if (section == null) return;

        for (String key : section.getKeys(false)) {
            ConfigurationSection regionSection = section.getConfigurationSection(key);
            if (regionSection == null) continue;

            String world = regionSection.getString("world", "world");
            int minX = regionSection.getInt("min-x", 0);
            int minY = regionSection.getInt("min-y", -64);
            int minZ = regionSection.getInt("min-z", 0);
            int maxX = regionSection.getInt("max-x", 0);
            int maxY = regionSection.getInt("max-y", 320);
            int maxZ = regionSection.getInt("max-z", 0);

            regions.add(new CuboidRegion(key, world, minX, minY, minZ, maxX, maxY, maxZ));
        }
    }

    /**
     * Save a new region to the plugin configuration and reload.
     *
     * @param plugin the plugin instance
     * @param name   the region name
     * @param world  the world name
     * @param pos1   first corner location
     * @param pos2   second corner location
     */
    public void saveRegion(JavaPlugin plugin, String name, String world, Location pos1, Location pos2) {
        FileConfiguration config = plugin.getConfig();

        int minX = Math.min(pos1.getBlockX(), pos2.getBlockX());
        int minY = Math.min(pos1.getBlockY(), pos2.getBlockY());
        int minZ = Math.min(pos1.getBlockZ(), pos2.getBlockZ());
        int maxX = Math.max(pos1.getBlockX(), pos2.getBlockX());
        int maxY = Math.max(pos1.getBlockY(), pos2.getBlockY());
        int maxZ = Math.max(pos1.getBlockZ(), pos2.getBlockZ());

        String path = "regions." + name;
        config.set(path + ".world", world);
        config.set(path + ".min-x", minX);
        config.set(path + ".min-y", minY);
        config.set(path + ".min-z", minZ);
        config.set(path + ".max-x", maxX);
        config.set(path + ".max-y", maxY);
        config.set(path + ".max-z", maxZ);

        plugin.saveConfig();

        // Add to active regions
        regions.add(new CuboidRegion(name, world, minX, minY, minZ, maxX, maxY, maxZ));
    }

    /**
     * Remove a region by name from the config and active list.
     *
     * @param plugin the plugin instance
     * @param name   the region name
     * @return true if found and removed
     */
    public boolean removeRegion(JavaPlugin plugin, String name) {
        boolean removed = regions.removeIf(r -> r.name().equalsIgnoreCase(name));
        if (removed) {
            plugin.getConfig().set("regions." + name, null);
            plugin.saveConfig();
        }
        return removed;
    }

    /**
     * Check if a location is within any monitored region.
     * Returns true if no regions are defined (apply everywhere).
     *
     * @param location the location to check
     * @return true if the location is inside a monitored region (or no regions defined)
     */
    public boolean isInRegion(Location location) {
        if (regions.isEmpty()) return true;
        for (CuboidRegion region : regions) {
            if (region.contains(location)) return true;
        }
        return false;
    }
}
