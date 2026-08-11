package com.simpleac.anticheat.checks;

import com.simpleac.anticheat.PlayerData;
import com.simpleac.anticheat.SimpleAntiCheat;
import com.simpleac.anticheat.ViolationManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Detects "FastEat"/"FastConsume" cheats: finishing an eating/drinking
 * animation significantly faster than the vanilla ~1.6s (32 ticks) it
 * actually takes.
 */
public class FastConsumeCheck implements Listener {

    private final SimpleAntiCheat plugin;
    private final ViolationManager violationManager;

    public FastConsumeCheck(SimpleAntiCheat plugin) {
        this.plugin = plugin;
        this.violationManager = plugin.getViolationManager();
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (!event.getAction().name().contains("RIGHT_CLICK")) return;

        ItemStack item = event.getItem();
        if (item == null || !isConsumable(item.getType())) return;

        PlayerData data = violationManager.getData(event.getPlayer());
        if (data.getEatStartTime() == 0) {
            data.setEatStartTime(System.currentTimeMillis());
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent event) {
        if (!plugin.getConfig().getBoolean("checks.fastconsume.enabled", true)) return;

        Player player = event.getPlayer();
        PlayerData data = violationManager.getData(player);
        long startTime = data.getEatStartTime();
        data.setEatStartTime(0);

        if (player.hasPermission("simpleac.bypass")) return;
        if (startTime == 0) return;

        long elapsed = System.currentTimeMillis() - startTime;

        // Vanilla eating/drinking takes ~1610ms (32 ticks). Use a lower bound with
        // generous tolerance for network jitter and (legitimate) hunger effects.
        long minExpectedMillis = plugin.getConfig().getLong("checks.fastconsume.min-consume-ms", 1000);
        double vlAdd = plugin.getConfig().getDouble("checks.fastconsume.vl-add", 3);

        if (elapsed < minExpectedMillis) {
            violationManager.flag(player, "FastConsume", vlAdd, "elapsedMs=" + elapsed);
        }
    }

    private boolean isConsumable(Material type) {
        String name = type.name();
        return type.isEdible() || name.contains("POTION") || name.equals("MILK_BUCKET");
    }
}
