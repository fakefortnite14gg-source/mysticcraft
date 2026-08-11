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

        // Wenn ein Spieler Fallschaden bekommen sollte, ihn aber (durch Client-Manipulation)
        // umgeht, wird das an anderer Stelle nicht direkt sichtbar. Dieser Check dient primär
        // dazu, verdächtig häufige Cancel-Versuche zu protokollieren (z.B. durch andere Plugins/
        // Packet-Manipulation). Grundlegende Sanity-Prüfung:
        if (event.isCancelled()) {
            double vlAdd = plugin.getConfig().getDouble("checks.nofall.vl-add", 3);
            violationManager.flag(player, "NoFall", vlAdd, "fall damage event was cancelled");
        }
    }
}
