package com.simpleac.anticheat.checks;

import com.simpleac.anticheat.PlayerData;
import com.simpleac.anticheat.SimpleAntiCheat;
import com.simpleac.anticheat.ViolationManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.Deque;

/**
 * Detects "Timer" cheats: clients that manipulate their game loop to send
 * movement updates faster than the vanilla client would (effectively speeding
 * up time for that player, e.g. faster mining/attacking/movement ticks).
 * Tracks movement timestamps in a 1-second sliding window, similar in spirit
 * to Grim's TimerCheck, but based on Bukkit's move events rather than raw packets.
 */
public class TimerCheck implements Listener {

    private final SimpleAntiCheat plugin;
    private final ViolationManager violationManager;

    public TimerCheck(SimpleAntiCheat plugin) {
        this.plugin = plugin;
        this.violationManager = plugin.getViolationManager();
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (!plugin.getConfig().getBoolean("checks.timer.enabled", true)) return;

        Player player = event.getPlayer();
        if (player.hasPermission("simpleac.bypass")) return;
        if (player.isInsideVehicle()) return;

        PlayerData data = violationManager.getData(player);
        Deque<Long> timestamps = data.getMoveTimestamps();
        long now = System.currentTimeMillis();
        timestamps.addLast(now);

        while (!timestamps.isEmpty() && now - timestamps.peekFirst() > 1000) {
            timestamps.pollFirst();
        }

        // Vanilla sends roughly 20-22 move updates per second while moving.
        // Generous tolerance to avoid false positives from lag spikes/packet bursts.
        int maxMovesPerSecond = plugin.getConfig().getInt("checks.timer.max-moves-per-second", 30);
        double vlAdd = plugin.getConfig().getDouble("checks.timer.vl-add", 2);

        if (timestamps.size() > maxMovesPerSecond) {
            violationManager.flag(player, "Timer", vlAdd,
                    "movesPerSecond=" + timestamps.size() + " max=" + maxMovesPerSecond);
            timestamps.clear();
        }
    }
}
