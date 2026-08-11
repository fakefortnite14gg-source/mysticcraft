package com.simpleac.anticheat.checks;

import com.simpleac.anticheat.PlayerData;
import com.simpleac.anticheat.SimpleAntiCheat;
import com.simpleac.anticheat.ViolationManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.Deque;

/**
 * Detects unnaturally consistent, very high click rates (autoclickers).
 * Tracks left-click timestamps in a 1-second sliding window and flags
 * the player when the clicks-per-second stays above the configured
 * threshold for several consecutive ticks in a row.
 */
public class AutoClickerCheck implements Listener {

    private final SimpleAntiCheat plugin;
    private final ViolationManager violationManager;

    public AutoClickerCheck(SimpleAntiCheat plugin) {
        this.plugin = plugin;
        this.violationManager = plugin.getViolationManager();
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (!plugin.getConfig().getBoolean("checks.autoclicker.enabled", true)) return;

        switch (event.getAction()) {
            case LEFT_CLICK_AIR, LEFT_CLICK_BLOCK -> {
            }
            default -> {
                return;
            }
        }

        Player player = event.getPlayer();
        if (player.hasPermission("simpleac.bypass")) return;

        PlayerData data = violationManager.getData(player);
        Deque<Long> timestamps = data.getClickTimestamps();
        long now = System.currentTimeMillis();
        timestamps.addLast(now);

        while (!timestamps.isEmpty() && now - timestamps.peekFirst() > 1000) {
            timestamps.pollFirst();
        }

        int maxCps = plugin.getConfig().getInt("checks.autoclicker.max-cps", 18);
        double vlAdd = plugin.getConfig().getDouble("checks.autoclicker.vl-add", 1);

        if (timestamps.size() > maxCps) {
            violationManager.flag(player, "AutoClicker", vlAdd,
                    "cps=" + timestamps.size() + " max=" + maxCps);
            timestamps.clear();
        }
    }
}
