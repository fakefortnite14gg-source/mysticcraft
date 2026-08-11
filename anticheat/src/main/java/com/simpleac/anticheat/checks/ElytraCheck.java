package com.simpleac.anticheat.checks;

import com.simpleac.anticheat.SimpleAntiCheat;
import com.simpleac.anticheat.ViolationManager;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

/**
 * Detects unrealistic gliding speed while using an Elytra ("ElytraFly" style
 * exploits that keep boosting speed far past what firework-assisted gliding
 * can realistically achieve).
 */
public class ElytraCheck implements Listener {

    private final SimpleAntiCheat plugin;
    private final ViolationManager violationManager;

    public ElytraCheck(SimpleAntiCheat plugin) {
        this.plugin = plugin;
        this.violationManager = plugin.getViolationManager();
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (!plugin.getConfig().getBoolean("checks.elytra.enabled", true)) return;

        Player player = event.getPlayer();
        if (player.hasPermission("simpleac.bypass")) return;
        if (!player.isGliding()) return;
        if (player.getGameMode().name().contains("CREATIVE") || player.getGameMode().name().contains("SPECTATOR")) {
            return;
        }

        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) return;

        double dx = to.getX() - from.getX();
        double dy = to.getY() - from.getY();
        double dz = to.getZ() - from.getZ();
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

        // Firework-boosted elytra flight can legitimately reach high speeds, so this
        // threshold is deliberately generous - it only catches extreme outliers.
        double maxSpeed = plugin.getConfig().getDouble("checks.elytra.max-speed", 10.0);
        double vlAdd = plugin.getConfig().getDouble("checks.elytra.vl-add", 2);

        if (distance > maxSpeed) {
            violationManager.flag(player, "ElytraFly", vlAdd,
                    String.format("dist=%.2f max=%.2f", distance, maxSpeed));
        }
    }
}
