package com.simpleac.anticheat.checks;

import com.simpleac.anticheat.PlayerData;
import com.simpleac.anticheat.SimpleAntiCheat;
import com.simpleac.anticheat.ViolationManager;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.potion.PotionEffectType;

public class MovementCheck implements Listener {

    private final SimpleAntiCheat plugin;
    private final ViolationManager violationManager;

    public MovementCheck(SimpleAntiCheat plugin) {
        this.plugin = plugin;
        this.violationManager = plugin.getViolationManager();
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("simpleac.bypass")) return;
        if (player.getGameMode().name().contains("CREATIVE") || player.getGameMode().name().contains("SPECTATOR")) {
            return;
        }
        if (player.isFlying() || player.getAllowFlight()) return;
        if (player.isInsideVehicle()) return;

        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) return;

        PlayerData data = violationManager.getData(player);

        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);

        // --- SPEED CHECK ---
        if (plugin.getConfig().getBoolean("checks.speed.enabled", true)) {
            double maxSpeed = plugin.getConfig().getDouble("checks.speed.max-horizontal-speed", 0.42);

            // Account for speed potion effects
            int speedAmplifier = 0;
            if (player.hasPotionEffect(PotionEffectType.SPEED)) {
                speedAmplifier = player.getPotionEffect(PotionEffectType.SPEED).getAmplifier() + 1;
            }
            double allowedSpeed = maxSpeed + (speedAmplifier * 0.09);

            // Tolerance for sprinting, ice, slime blocks etc. - generous buffer
            allowedSpeed *= 1.6;

            if (horizontalDistance > allowedSpeed && player.getVehicle() == null) {
                double vlAdd = plugin.getConfig().getDouble("checks.speed.vl-add", 1);
                violationManager.flag(player, "Speed",
                        vlAdd, String.format("dist=%.2f allowed=%.2f", horizontalDistance, allowedSpeed));
            }
        }

        // --- FLY CHECK ---
        if (plugin.getConfig().getBoolean("checks.fly.enabled", true)) {
            boolean onGround = player.isOnGround();
            boolean hasLevitation = player.hasPotionEffect(PotionEffectType.LEVITATION);
            boolean hasSlowFalling = player.hasPotionEffect(PotionEffectType.SLOW_FALLING);
            boolean nearWaterOrLadder = isNearClimbableOrLiquid(player);

            if (!onGround && !hasLevitation && !hasSlowFalling && !nearWaterOrLadder) {
                data.incrementAirTicks();
            } else {
                data.setAirTicks(0);
            }

            int maxAirTicks = plugin.getConfig().getInt("checks.fly.max-airtime-ticks", 40);
            if (data.getAirTicks() > maxAirTicks) {
                double vlAdd = plugin.getConfig().getDouble("checks.fly.vl-add", 2);
                violationManager.flag(player, "Fly", vlAdd, "airTicks=" + data.getAirTicks());
                data.setAirTicks(0);
            }
        }

        data.setLastLocation(to);
        data.setLastMoveTime(System.currentTimeMillis());
    }

    @EventHandler
    public void onToggleFlight(PlayerToggleFlightEvent event) {
        // Reset when flight is legitimately allowed (Creative/Elytra/fly permission)
        Player player = event.getPlayer();
        PlayerData data = violationManager.getData(player);
        data.setAirTicks(0);
    }

    private boolean isNearClimbableOrLiquid(Player player) {
        Location loc = player.getLocation();
        try {
            return loc.getBlock().isLiquid()
                    || loc.getBlock().getType().name().contains("LADDER")
                    || loc.getBlock().getType().name().contains("VINE")
                    || player.isGliding()
                    || loc.clone().add(0, -1, 0).getBlock().isLiquid();
        } catch (Exception e) {
            return true; // when in doubt, avoid a false positive
        }
    }
}
