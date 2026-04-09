package com.turtle.anticobweb.command;

import com.turtle.anticobweb.core.AntiCobwebCore;
import com.turtle.anticobweb.manager.WandManager;
import com.turtle.anticobweb.region.CuboidRegion;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * Main command handler for /anticobweb (/acw).
 * Subcommands:
 *   /acw wand        — Toggle wand mode (golden axe for pos1/pos2 selection)
 *   /acw create <name> — Create a region from pos1 + pos2
 *   /acw remove <name> — Remove a region
 *   /acw list         — List all regions
 *   /acw reload       — Reload config
 */
public class AntiCobwebCommand implements CommandExecutor, TabCompleter {

    private final AntiCobwebCore core;

    public AntiCobwebCommand(AntiCobwebCore core) {
        this.core = core;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender, label);
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "reload" -> handleReload(sender);
            case "wand" -> handleWand(sender);
            case "create" -> handleCreate(sender, args, label);
            case "remove" -> handleRemove(sender, args, label);
            case "list" -> handleList(sender);
            default -> sender.sendMessage(core.colorize("&cLệnh không hợp lệ. Sử dụng &f/" + label + " &eđể xem hướng dẫn."));
        }
        return true;
    }

    private void sendHelp(CommandSender sender, String label) {
        sender.sendMessage(core.colorize("&6&l━━━━━ &e&lAntiCobweb &6&l━━━━━"));
        sender.sendMessage(core.colorize("&7 v" + core.getPlugin().getDescription().getVersion()));
        sender.sendMessage(core.colorize(""));
        sender.sendMessage(core.colorize("&e/" + label + " wand &8- &fBật/tắt chế độ chọn vùng"));
        sender.sendMessage(core.colorize("&e/" + label + " create <tên> &8- &fTạo region từ pos1 & pos2"));
        sender.sendMessage(core.colorize("&e/" + label + " remove <tên> &8- &fXóa region"));
        sender.sendMessage(core.colorize("&e/" + label + " list &8- &fDanh sách region"));
        sender.sendMessage(core.colorize("&e/" + label + " reload &8- &fReload cấu hình"));
        sender.sendMessage(core.colorize("&6&l━━━━━━━━━━━━━━━━━━━━"));
    }

    // ==================== RELOAD ====================

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("anticobweb.admin")) {
            sender.sendMessage(core.colorize("&cBạn không có quyền sử dụng lệnh này."));
            return;
        }
        core.loadConfig();
        sender.sendMessage(core.colorize("&a✔ &fĐã reload cấu hình AntiCobweb!"));
    }

    // ==================== WAND ====================

    private void handleWand(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(core.colorize("&cChỉ player mới sử dụng được lệnh này."));
            return;
        }
        if (!player.hasPermission("anticobweb.admin")) {
            sender.sendMessage(core.colorize("&cBạn không có quyền sử dụng lệnh này."));
            return;
        }

        WandManager wandManager = core.getWandManager();

        if (wandManager.hasWand(player.getUniqueId())) {
            // Toggle off
            wandManager.disableWand(player.getUniqueId());
            player.sendMessage(core.colorize("&c&l✖ &fĐã tắt chế độ wand."));
        } else {
            // Toggle on — give golden axe
            wandManager.enableWand(player.getUniqueId());
            giveWandItem(player);
            player.sendMessage(core.colorize("&a&l✔ &fĐã bật chế độ wand!"));
            player.sendMessage(core.colorize("&7  ◆ &eClick trái &7block = &aPos1"));
            player.sendMessage(core.colorize("&7  ◆ &eClick phải &7block = &bPos2"));
            player.sendMessage(core.colorize("&7  ◆ Sau đó dùng &e/" + "acw create <tên> &7để tạo region."));
        }
    }

    /**
     * Give the player a golden axe wand item with custom name/lore.
     */
    private void giveWandItem(Player player) {
        // Check if player already has a wand item
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == Material.GOLDEN_AXE && item.hasItemMeta()) {
                ItemMeta meta = item.getItemMeta();
                if (meta != null && meta.hasDisplayName() && meta.getDisplayName().contains("ACW Wand")) {
                    return; // Already has wand
                }
            }
        }

        ItemStack wand = new ItemStack(Material.GOLDEN_AXE);
        ItemMeta meta = wand.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(core.colorize("&6&l⚡ &e&lACW Wand"));
            List<String> lore = new ArrayList<>();
            lore.add(core.colorize("&7Click trái = &aPos1"));
            lore.add(core.colorize("&7Click phải = &bPos2"));
            lore.add(core.colorize("&8AntiCobweb Region Selector"));
            meta.setLore(lore);
            wand.setItemMeta(meta);
        }
        player.getInventory().addItem(wand);
    }

    // ==================== CREATE ====================

    private void handleCreate(CommandSender sender, String[] args, String label) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(core.colorize("&cChỉ player mới sử dụng được lệnh này."));
            return;
        }
        if (!player.hasPermission("anticobweb.admin")) {
            sender.sendMessage(core.colorize("&cBạn không có quyền sử dụng lệnh này."));
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(core.colorize("&cSử dụng: &f/" + label + " create <tên>"));
            return;
        }

        String regionName = args[1].toLowerCase();
        WandManager wandManager = core.getWandManager();

        // Check if both positions are set
        if (!wandManager.hasBothPositions(player.getUniqueId())) {
            sender.sendMessage(core.colorize("&cBạn chưa chọn đủ 2 vị trí! Dùng &f/" + label + " wand &cđể chọn."));
            return;
        }

        // Check if region name already exists
        for (CuboidRegion region : core.getRegionManager().getRegions()) {
            if (region.name().equalsIgnoreCase(regionName)) {
                sender.sendMessage(core.colorize("&cRegion &f" + regionName + " &cđã tồn tại! Dùng &f/" + label + " remove " + regionName + " &cđể xóa trước."));
                return;
            }
        }

        Location pos1 = wandManager.getPos1(player.getUniqueId());
        Location pos2 = wandManager.getPos2(player.getUniqueId());

        // Validate same world
        if (pos1.getWorld() == null || pos2.getWorld() == null || !pos1.getWorld().equals(pos2.getWorld())) {
            sender.sendMessage(core.colorize("&cHai vị trí phải cùng 1 world!"));
            return;
        }

        String worldName = pos1.getWorld().getName();

        // Save region
        core.getRegionManager().saveRegion(core.getPlugin(), regionName, worldName, pos1, pos2);

        // Clear wand selections
        wandManager.disableWand(player.getUniqueId());

        int minX = Math.min(pos1.getBlockX(), pos2.getBlockX());
        int minY = Math.min(pos1.getBlockY(), pos2.getBlockY());
        int minZ = Math.min(pos1.getBlockZ(), pos2.getBlockZ());
        int maxX = Math.max(pos1.getBlockX(), pos2.getBlockX());
        int maxY = Math.max(pos1.getBlockY(), pos2.getBlockY());
        int maxZ = Math.max(pos1.getBlockZ(), pos2.getBlockZ());

        sender.sendMessage(core.colorize("&a&l✔ &fĐã tạo region &e" + regionName + "&f!"));
        sender.sendMessage(core.colorize("&7  World: &f" + worldName));
        sender.sendMessage(core.colorize("&7  Min: &e" + minX + "&7, &e" + minY + "&7, &e" + minZ));
        sender.sendMessage(core.colorize("&7  Max: &e" + maxX + "&7, &e" + maxY + "&7, &e" + maxZ));
        sender.sendMessage(core.colorize("&7  AntiCobweb sẽ giám sát khu vực này."));
    }

    // ==================== REMOVE ====================

    private void handleRemove(CommandSender sender, String[] args, String label) {
        if (!sender.hasPermission("anticobweb.admin")) {
            sender.sendMessage(core.colorize("&cBạn không có quyền sử dụng lệnh này."));
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(core.colorize("&cSử dụng: &f/" + label + " remove <tên>"));
            return;
        }

        String regionName = args[1].toLowerCase();
        boolean removed = core.getRegionManager().removeRegion(core.getPlugin(), regionName);

        if (removed) {
            sender.sendMessage(core.colorize("&a✔ &fĐã xóa region &e" + regionName + "&f."));
        } else {
            sender.sendMessage(core.colorize("&cKhông tìm thấy region &f" + regionName + "&c."));
        }
    }

    // ==================== LIST ====================

    private void handleList(CommandSender sender) {
        if (!sender.hasPermission("anticobweb.admin")) {
            sender.sendMessage(core.colorize("&cBạn không có quyền sử dụng lệnh này."));
            return;
        }

        List<CuboidRegion> regions = core.getRegionManager().getRegions();

        if (regions.isEmpty()) {
            sender.sendMessage(core.colorize("&6&lAntiCobweb &8- &7Chưa có region nào. &f(Giám sát toàn bộ)"));
            return;
        }

        sender.sendMessage(core.colorize("&6&l━━━━━ &e&lDanh sách Region &6&l━━━━━"));
        for (CuboidRegion region : regions) {
            sender.sendMessage(core.colorize("&e " + region.name() + " &7- &f" + region.world()
                    + " &7[&e" + region.minX() + "&7,&e" + region.minY() + "&7,&e" + region.minZ()
                    + " &7→ &e" + region.maxX() + "&7,&e" + region.maxY() + "&7,&e" + region.maxZ() + "&7]"));
        }
        sender.sendMessage(core.colorize("&7Tổng: &f" + regions.size() + " &7region(s)"));
    }

    // ==================== TAB COMPLETE ====================

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] args) {
        List<String> completions = new ArrayList<>();

        if (!sender.hasPermission("anticobweb.admin")) return completions;

        if (args.length == 1) {
            List<String> subs = List.of("wand", "create", "remove", "list", "reload");
            String input = args[0].toLowerCase();
            for (String sub : subs) {
                if (sub.startsWith(input)) completions.add(sub);
            }
        } else if (args.length == 2) {
            String sub = args[0].toLowerCase();
            if (sub.equals("remove")) {
                String input = args[1].toLowerCase();
                for (CuboidRegion region : core.getRegionManager().getRegions()) {
                    if (region.name().toLowerCase().startsWith(input)) {
                        completions.add(region.name());
                    }
                }
            } else if (sub.equals("create")) {
                completions.add("<tên_region>");
            }
        }

        return completions;
    }
}
