package com.simpleac.anticheat.checks;

import com.simpleac.anticheat.SimpleAntiCheat;
import com.simpleac.anticheat.ViolationManager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.util.Vector;

public class CombatCheck implements Listener {

    private final SimpleAntiCheat plugin;
    private final ViolationManager violationManager;

    public CombatCheck(SimpleAntiCheat plugin) {
        this.plugin = plugin;
        this.violationManager = plugin.getViolationManager();
    }

    @EventHandler(ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent event) {
        if (!plugin.getConfig().getBoolean("checks.killaura.enabled", true)) return;
        if (!(event.getDamager() instanceof Player attacker)) return;
        Entity target = event.getEntity();

        if (attacker.hasPermission("simpleac.bypass")) return;

        double maxDistance = plugin.getConfig().getDouble("checks.killaura.max-attack-distance", 4.2);
        double distance = attacker.getEyeLocation().distance(target.getLocation());

        double vlAdd = plugin.getConfig().getDouble("checks.killaura.vl-add", 2);

        // --- REACH CHECK ---
        if (distance > maxDistance) {
            violationManager.flag(attacker, "Reach", vlAdd,
                    String.format("distance=%.2f max=%.2f", distance, maxDistance));
        }

        // --- ANGLE CHECK (grobe Killaura-Erkennung) ---
        double maxAngleDiff = plugin.getConfig().getDouble("checks.killaura.max-angle-diff", 65.0);
        Vector toTarget = target.getLocation().toVector().subtract(attacker.getEyeLocation().toVector()).normalize();
        Vector lookDirection = attacker.getEyeLocation().getDirection().normalize();

        double dot = toTarget.dot(lookDirection);
        dot = Math.max(-1.0, Math.min(1.0, dot));
        double angleDiffDegrees = Math.toDegrees(Math.acos(dot));

        if (angleDiffDegrees > maxAngleDiff) {
            violationManager.flag(attacker, "Killaura", vlAdd,
                    String.format("angleDiff=%.1f max=%.1f", angleDiffDegrees, maxAngleDiff));
        }
    }
}
