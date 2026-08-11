package com.simpleac.anticheat.checks;

import com.simpleac.anticheat.PlayerData;
import com.simpleac.anticheat.SimpleAntiCheat;
import com.simpleac.anticheat.ViolationManager;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;

public class FastBreakCheck implements Listener {

    private final SimpleAntiCheat plugin;
    private final ViolationManager violationManager;

    public FastBreakCheck(SimpleAntiCheat plugin) {
        this.plugin = plugin;
        this.violationManager = plugin.getViolationManager();
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockDamage(BlockDamageEvent event) {
        if (!plugin.getConfig().getBoolean("checks.fastbreak.enabled", true)) return;
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE) return;

        PlayerData data = violationManager.getData(player);
        data.setBreakStartTime(System.currentTimeMillis());
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (!plugin.getConfig().getBoolean("checks.fastbreak.enabled", true)) return;
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE) return;
        if (player.hasPermission("simpleac.bypass")) return;

        Material type = event.getBlock().getType();
        // Sehr weiche Blöcke ignorieren (z.B. Schnee, Gras) - hohe False-Positive-Gefahr
        if (isInstantOrSoft(type)) return;

        PlayerData data = violationManager.getData(player);
        long elapsed = System.currentTimeMillis() - data.getBreakStartTime();

        // Grobe Mindestzeit: sehr harte Blöcke ohne passendes Werkzeug brauchen länger,
        // hier nur ein simpler Sanity-Check gegen 0ms/Instant-Break-Exploits ohne Tool.
        long minExpectedMillis = 90; // konservativ, um False Positives zu vermeiden

        if (data.getBreakStartTime() > 0 && elapsed < minExpectedMillis) {
            double vlAdd = plugin.getConfig().getDouble("checks.fastbreak.vl-add", 2);
            violationManager.flag(player, "FastBreak", vlAdd,
                    "block=" + type + " elapsedMs=" + elapsed);
        }
    }

    private boolean isInstantOrSoft(Material type) {
        String name = type.name();
        return name.contains("LEAVES") || name.contains("GRASS") || name.contains("SNOW")
                || name.contains("FLOWER") || name.contains("SAPLING") || name.contains("MUSHROOM")
                || name.contains("TORCH") || name.contains("SEEDS") || name.contains("VINE")
                || name.contains("WEB") || name.contains("SUGAR_CANE") || name.contains("BAMBOO");
    }
}
