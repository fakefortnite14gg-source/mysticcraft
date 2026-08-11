package com.simpleac.anticheat;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ViolationManager {

    private final SimpleAntiCheat plugin;
    private final Map<UUID, PlayerData> dataMap = new ConcurrentHashMap<>();

    public ViolationManager(SimpleAntiCheat plugin) {
        this.plugin = plugin;
    }

    public PlayerData getData(Player player) {
        return dataMap.computeIfAbsent(player.getUniqueId(), PlayerData::new);
    }

    public void removeData(Player player) {
        dataMap.remove(player.getUniqueId());
    }

    public void flag(Player player, String checkName, double vlAdd, String details) {
        if (player.hasPermission("simpleac.bypass")) {
            return;
        }

        PlayerData data = getData(player);
        data.addViolation(vlAdd);

        int alertThreshold = plugin.getConfig().getInt("settings.alert-threshold", 5);
        int kickThreshold = plugin.getConfig().getInt("settings.kick-threshold", 20);
        boolean broadcastAlerts = plugin.getConfig().getBoolean("settings.broadcast-alerts", true);
        boolean autoKick = plugin.getConfig().getBoolean("settings.auto-kick", true);

        plugin.getLogger().info(String.format(
                "[%s] %s triggered %s (VL: %.1f) - %s",
                plugin.getPluginName(), player.getName(), checkName, data.getViolationLevel(), details));

        if (broadcastAlerts && data.getViolationLevel() >= alertThreshold) {
            String msg = ChatColor.RED + "[AC] " + ChatColor.YELLOW + player.getName()
                    + ChatColor.GRAY + " -> " + ChatColor.WHITE + checkName
                    + ChatColor.GRAY + " (VL: " + ChatColor.WHITE
                    + String.format("%.1f", data.getViolationLevel()) + ChatColor.GRAY + ")";
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (online.hasPermission("simpleac.alerts")) {
                    online.sendMessage(msg);
                }
            }
        }

        if (autoKick && data.getViolationLevel() >= kickThreshold) {
            String networkName = plugin.getConfig().getString("kick-message.network-name", "Mystic Craft");
            String discord = plugin.getConfig().getString("kick-message.discord", "discord.gg/gekAgqkVqx");
            String title = plugin.getConfig().getString("kick-message.title", "You have been kicked!");

            String reason = checkName + " (VL: " + String.format("%.1f", data.getViolationLevel()) + ")";

            KickMessageBuilder builder = new KickMessageBuilder(networkName, discord);
            String kickMessage = builder.build(title, reason, plugin.getPluginName(), "");

            player.kickPlayer(kickMessage);
            plugin.getLogger().warning("[" + plugin.getPluginName() + "] " + player.getName()
                    + " was kicked (" + checkName + ").");
            data.resetViolation();
        }
    }

    public void decayAll() {
        double decayAmount = plugin.getConfig().getDouble("settings.decay-amount", 1);
        for (PlayerData data : dataMap.values()) {
            data.decay(decayAmount);
        }
    }
}
