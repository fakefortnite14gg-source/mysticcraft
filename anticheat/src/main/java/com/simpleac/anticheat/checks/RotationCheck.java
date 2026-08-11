package com.simpleac.anticheat.checks;

import com.simpleac.anticheat.SimpleAntiCheat;
import com.simpleac.anticheat.ViolationManager;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

/**
 * Detects impossible look angles ("BadPackets"-style check, as used by Grim/Vulcan).
 * A legitimate vanilla client can never send a pitch outside [-90, 90] or a
 * NaN/infinite yaw or pitch. Clients that inject raw rotation packets (some
 * aimbots/killaura variants, or malformed packet exploits) sometimes do.
 */
public class RotationCheck implements Listener {

    private final SimpleAntiCheat plugin;
    private final ViolationManager violationManager;

    public RotationCheck(SimpleAntiCheat plugin) {
        this.plugin = plugin;
        this.violationManager = plugin.getViolationManager();
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (!plugin.getConfig().getBoolean("checks.rotation.enabled", true)) return;

        Player player = event.getPlayer();
        if (player.hasPermission("simpleac.bypass")) return;

        Location to = event.getTo();
        if (to == null) return;

        float pitch = to.getPitch();
        float yaw = to.getYaw();
        double vlAdd = plugin.getConfig().getDouble("checks.rotation.vl-add", 5);

        if (Float.isNaN(pitch) || Float.isInfinite(pitch) || Float.isNaN(yaw) || Float.isInfinite(yaw)) {
            violationManager.flag(player, "Rotation", vlAdd, "non-finite pitch/yaw");
            return;
        }

        if (pitch > 90.0f || pitch < -90.0f) {
            violationManager.flag(player, "Rotation", vlAdd,
                    "invalid pitch=" + String.format("%.2f", pitch));
        }
    }
}
