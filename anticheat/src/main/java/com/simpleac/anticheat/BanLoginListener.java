package com.simpleac.anticheat;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;

public class BanLoginListener implements Listener {

    private final SimpleAntiCheat plugin;

    public BanLoginListener(SimpleAntiCheat plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onLogin(PlayerLoginEvent event) {
        String playerName = event.getPlayer().getName();
        BanEntry ban = plugin.getBanManager().getBan(playerName);
        if (ban == null) {
            return;
        }

        String networkName = plugin.getConfig().getString("kick-message.network-name", "Mystic Craft");
        String discord = plugin.getConfig().getString("kick-message.discord", "discord.gg/gekAgqkVqx");
        String title = ban.isPermanent() ? "You are permanently banned!" : "You are temporarily banned!";
        String time = ban.isPermanent() ? "Permanent" : DurationParser.formatRemaining(ban.getExpiresAt() - System.currentTimeMillis());

        KickMessageBuilder builder = new KickMessageBuilder(networkName, discord);
        String message = builder.build(title, ban.getReason(), ban.getStaff(), time);

        event.disallow(PlayerLoginEvent.Result.KICK_BANNED, message);
    }
}
