package com.simpleac.anticheat.checks;

import com.simpleac.anticheat.PlayerData;
import com.simpleac.anticheat.SimpleAntiCheat;
import com.simpleac.anticheat.ViolationManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

import java.util.Deque;

/**
 * Detects unnaturally fast, sustained inventory clicking (e.g. macro/auto-clicker
 * software used for GUI actions like fast trading, sorting, or item-duplication
 * exploit attempts) - similar in spirit to Grim's Inventory-category checks.
 */
public class InventoryCheck implements Listener {

    private final SimpleAntiCheat plugin;
    private final ViolationManager violationManager;

    public InventoryCheck(SimpleAntiCheat plugin) {
        this.plugin = plugin;
        this.violationManager = plugin.getViolationManager();
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        if (!plugin.getConfig().getBoolean("checks.inventory.enabled", true)) return;
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (player.hasPermission("simpleac.bypass")) return;

        PlayerData data = violationManager.getData(player);
        Deque<Long> timestamps = data.getInventoryClickTimestamps();
        long now = System.currentTimeMillis();
        timestamps.addLast(now);

        while (!timestamps.isEmpty() && now - timestamps.peekFirst() > 1000) {
            timestamps.pollFirst();
        }

        int maxClicksPerSecond = plugin.getConfig().getInt("checks.inventory.max-clicks-per-second", 16);
        double vlAdd = plugin.getConfig().getDouble("checks.inventory.vl-add", 1);

        if (timestamps.size() > maxClicksPerSecond) {
            violationManager.flag(player, "FastInventory", vlAdd,
                    "clicksPerSecond=" + timestamps.size() + " max=" + maxClicksPerSecond);
            timestamps.clear();
        }
    }
}
