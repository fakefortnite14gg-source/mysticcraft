package com.simpleac.anticheat.checks;

import com.simpleac.anticheat.PlayerData;
import com.simpleac.anticheat.SimpleAntiCheat;
import com.simpleac.anticheat.ViolationManager;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Detects "NoSlow" cheats: the vanilla client is slowed down while blocking
 * with a shield, eating, or drinking. Modified clients sometimes suppress that
 * slowdown while still triggering the action, letting the player move at full
 * speed while "eating"/blocking.
 */
public class NoSlowCheck implements Listener {

    private final SimpleAntiCheat plugin;
    private final ViolationManager violationManager;

    public NoSlowCheck(SimpleAntiCheat plugin) {
        this.plugin = plugin;
        this.violationManager = plugin.getViolationManager();
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction().name().contains("RIGHT_CLICK")) {
            ItemStack item = event.getItem();
            if (item != null && isConsumable(item.getType())) {
                PlayerData data = violationManager.getData(event.getPlayer());
                data.setEating(true);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent event) {
        PlayerData data = violationManager.getData(event.getPlayer());
        data.setEating(false);
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (!plugin.getConfig().getBoolean("checks.noslow.enabled", true)) return;

        Player player = event.getPlayer();
        if (player.hasPermission("simpleac.bypass")) return;
        if (player.getGameMode().name().contains("CREATIVE") || player.getGameMode().name().contains("SPECTATOR")) {
            return;
        }

        PlayerData data = violationManager.getData(player);
        boolean slowedActionActive = player.isBlocking() || data.isEating();
        if (!slowedActionActive) return;

        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) return;

        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);

        // Vanilla limits movement to ~0.2 blocks/tick while blocking/eating/drinking.
        // Generous tolerance for slopes, stairs and desync.
        double maxSlowedSpeed = plugin.getConfig().getDouble("checks.noslow.max-slowed-speed", 0.2) * 1.8;
        double vlAdd = plugin.getConfig().getDouble("checks.noslow.vl-add", 1);

        if (horizontalDistance > maxSlowedSpeed) {
            violationManager.flag(player, "NoSlow", vlAdd,
                    String.format("dist=%.2f allowed=%.2f (blocking/eating)", horizontalDistance, maxSlowedSpeed));
        }
    }

    private boolean isConsumable(Material type) {
        String name = type.name();
        return type.isEdible() || name.contains("POTION") || name.equals("MILK_BUCKET");
    }
}
