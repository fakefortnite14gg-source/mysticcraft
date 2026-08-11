package com.simpleac.anticheat.checks;

import com.simpleac.anticheat.PlayerData;
import com.simpleac.anticheat.SimpleAntiCheat;
import com.simpleac.anticheat.ViolationManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;

import java.util.Deque;

/**
 * Detects "scaffold" style bridging: placing blocks far faster than legitimately
 * possible while looking almost straight ahead instead of down at the placement
 * position. This is a lightweight heuristic, not a full rotation/timer analysis.
 */
public class ScaffoldCheck implements Listener {

    private final SimpleAntiCheat plugin;
    private final ViolationManager violationManager;

    public ScaffoldCheck(SimpleAntiCheat plugin) {
        this.plugin = plugin;
        this.violationManager = plugin.getViolationManager();
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (!plugin.getConfig().getBoolean("checks.scaffold.enabled", true)) return;

        Player player = event.getPlayer();
        if (player.hasPermission("simpleac.bypass")) return;

        PlayerData data = violationManager.getData(player);
        Deque<Long> timestamps = data.getBlockPlaceTimestamps();
        long now = System.currentTimeMillis();
        timestamps.addLast(now);

        while (!timestamps.isEmpty() && now - timestamps.peekFirst() > 1000) {
            timestamps.pollFirst();
        }

        int maxBlocksPerSecond = plugin.getConfig().getInt("checks.scaffold.max-blocks-per-second", 12);
        float maxPitch = (float) plugin.getConfig().getDouble("checks.scaffold.max-pitch-while-fast", 40.0);
        double vlAdd = plugin.getConfig().getDouble("checks.scaffold.vl-add", 2);

        float pitch = player.getLocation().getPitch();
        boolean lookingMostlyForward = pitch > -maxPitch; // not looking sufficiently downward

        if (timestamps.size() > maxBlocksPerSecond && lookingMostlyForward) {
            violationManager.flag(player, "Scaffold", vlAdd,
                    "blocksPerSecond=" + timestamps.size() + " pitch=" + String.format("%.1f", pitch));
            timestamps.clear();
        }
    }
}
