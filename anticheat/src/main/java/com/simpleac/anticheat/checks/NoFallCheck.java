package com.simpleac.anticheat.checks;

import com.simpleac.anticheat.SimpleAntiCheat;
import com.simpleac.anticheat.ViolationManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

public class NoFallCheck implements Listener {

    private final SimpleAntiCheat plugin;
    private final ViolationManager violationManager;

    public NoFallCheck(SimpleAntiCheat plugin) {
        this.plugin = plugin;
        this.violationManager = plugin.getViolationManager();
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!plugin.getConfig().getBoolean("checks.nofall.enabled", true)) return;
        if (!(event.getEntity() instanceof Player player)) return;
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL) return;

        // If a player should take fall damage but avoids it (through client manipulation),
        // that isn't directly visible elsewhere. This check mainly logs suspiciously frequent
        // cancel attempts (e.g. caused by other plugins/packet manipulation). Basic sanity check:
        if (event.isCancelled()) {
            double vlAdd = plugin.getConfig().getDouble("checks.nofall.vl-add", 3);
            violationManager.flag(player, "NoFall", vlAdd, "fall damage event was cancelled");
        }
    }
}
