package com.turtle.anticobweb.listener;

import com.turtle.anticobweb.core.AntiCobwebCore;
import com.turtle.anticobweb.manager.WandManager;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Listens for player interactions with the wand item (golden axe) to set pos1 and pos2.
 * Left-click = pos1, Right-click = pos2.
 */
public class WandListener implements Listener {

    private static final Material WAND_MATERIAL = Material.GOLDEN_AXE;

    private final AntiCobwebCore core;

    public WandListener(AntiCobwebCore core) {
        this.core = core;
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        WandManager wandManager = core.getWandManager();

        // Only process if wand mode is active for this player
        if (!wandManager.hasWand(player.getUniqueId())) return;

        // Check if holding the wand item
        ItemStack item = event.getItem();
        if (item == null || item.getType() != WAND_MATERIAL) return;

        // Check permission
        if (!player.hasPermission("anticobweb.admin")) return;

        Action action = event.getAction();

        // Left-click block = pos1
        if (action == Action.LEFT_CLICK_BLOCK && event.getClickedBlock() != null) {
            event.setCancelled(true);
            Location loc = event.getClickedBlock().getLocation();
            wandManager.setPos1(player.getUniqueId(), loc);

            player.sendMessage(core.colorize("&a&l✔ &aPos1 &fđã đặt tại &e" +
                    loc.getBlockX() + "&7, &e" + loc.getBlockY() + "&7, &e" + loc.getBlockZ() +
                    " &7(&f" + loc.getWorld().getName() + "&7)"));

            checkBothPositions(player);
            return;
        }

        // Right-click block = pos2
        if (action == Action.RIGHT_CLICK_BLOCK && event.getClickedBlock() != null) {
            event.setCancelled(true);
            Location loc = event.getClickedBlock().getLocation();
            wandManager.setPos2(player.getUniqueId(), loc);

            player.sendMessage(core.colorize("&a&l✔ &bPos2 &fđã đặt tại &e" +
                    loc.getBlockX() + "&7, &e" + loc.getBlockY() + "&7, &e" + loc.getBlockZ() +
                    " &7(&f" + loc.getWorld().getName() + "&7)"));

            checkBothPositions(player);
            return;
        }
    }

    /**
     * Notify the player when both positions are set.
     */
    private void checkBothPositions(Player player) {
        if (core.getWandManager().hasBothPositions(player.getUniqueId())) {
            player.sendMessage(core.colorize("&6&l⚡ &fCả 2 vị trí đã chọn! Dùng &e/acw create <tên> &fđể tạo region."));
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        core.getWandManager().cleanup(event.getPlayer().getUniqueId());
    }
}
