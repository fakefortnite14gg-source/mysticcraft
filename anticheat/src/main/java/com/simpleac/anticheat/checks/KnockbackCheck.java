package com.simpleac.anticheat.checks;

import com.simpleac.anticheat.SimpleAntiCheat;
import com.simpleac.anticheat.ViolationManager;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;

/**
 * Detects "AntiKnockback"/"NoKnockback" cheats: the server applies knockback
 * velocity whenever a player takes damage, but a modified client can silently
 * cancel or shrink the resulting movement so the player barely gets pushed.
 * Compares the player's velocity right before damage to their velocity a
 * couple of ticks later.
 */
public class KnockbackCheck implements Listener {

    private final SimpleAntiCheat plugin;
    private final ViolationManager violationManager;

    public KnockbackCheck(SimpleAntiCheat plugin) {
        this.plugin = plugin;
        this.violationManager = plugin.getViolationManager();
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!plugin.getConfig().getBoolean("checks.knockback.enabled", true)) return;
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.hasPermission("simpleac.bypass")) return;
        if (player.getGameMode().name().contains("CREATIVE") || player.getGameMode().name().contains("SPECTATOR")) {
            return;
        }
        // Fall damage / drowning / fire etc. don't apply horizontal knockback the same way.
        if (event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK
                && event.getCause() != EntityDamageEvent.DamageCause.ENTITY_SWEEP_ATTACK) {
            return;
        }
        if (player.isInsideVehicle() || player.isFlying()) return;

        // Reduced-knockback enchantments/attributes make the expected push much smaller;
        // skip those players entirely rather than risk false positives.
        var resistanceAttr = player.getAttribute(Attribute.GENERIC_KNOCKBACK_RESISTANCE);
        if (resistanceAttr != null && resistanceAttr.getValue() > 0.3) return;

        Vector before = player.getVelocity().clone();

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;
            Vector after = player.getVelocity();
            double delta = after.clone().subtract(before).length();

            double minExpectedDelta = plugin.getConfig().getDouble("checks.knockback.min-velocity-change", 0.03);
            double vlAdd = plugin.getConfig().getDouble("checks.knockback.vl-add", 2);

            if (delta < minExpectedDelta) {
                violationManager.flag(player, "Knockback", vlAdd,
                        String.format("velocityDelta=%.3f min=%.3f", delta, minExpectedDelta));
            }
        }, 2L);
    }
}
