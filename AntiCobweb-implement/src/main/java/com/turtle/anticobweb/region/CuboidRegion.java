package com.turtle.anticobweb.region;

import org.bukkit.Location;

/**
 * Represents a cuboid region defined by min/max coordinates in a specific world.
 */
public record CuboidRegion(
        String name,
        String world,
        int minX, int minY, int minZ,
        int maxX, int maxY, int maxZ
) {

    /**
     * Check if a location is within this cuboid region.
     *
     * @param location the location to check
     * @return true if the location is inside this region
     */
    public boolean contains(Location location) {
        if (location.getWorld() == null) return false;
        if (!location.getWorld().getName().equals(world)) return false;

        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();

        return x >= minX && x <= maxX
                && y >= minY && y <= maxY
                && z >= minZ && z <= maxZ;
    }
}
