package com.simpleac.anticheat;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;

public class TempBanCommand implements CommandExecutor {

    private final SimpleAntiCheat plugin;

    public TempBanCommand(SimpleAntiCheat plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("simpleac.tempban")) {
            sender.sendMessage(ChatColor.RED + "Dazu hast du keine Berechtigung.");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Nutzung: /tempban <spieler> <dauerz.B. 1d, 2h30m> [grund]");
            return true;
        }

        String targetName = args[0];
        String durationInput = args[1];
        long durationMillis = DurationParser.parseToMillis(durationInput);

        if (durationMillis <= 0) {
            sender.sendMessage(ChatColor.RED + "Ungültige Dauer. Beispiele: 30m, 2h, 1d, 1d12h");
            return true;
        }

        String reason = args.length > 2
                ? String.join(" ", Arrays.copyOfRange(args, 2, args.length))
                : "Kein Grund angegeben";
        String staff = sender instanceof Player ? sender.getName() : "Konsole";

        plugin.getBanManager().ban(targetName, reason, staff, durationMillis);

        String networkName = plugin.getConfig().getString("kick-message.network-name", "Mystic Craft");
        String discord = plugin.getConfig().getString("kick-message.discord", "discord.gg/gekAgqkVqx");
        String timeText = DurationParser.formatRemaining(durationMillis);
        KickMessageBuilder builder = new KickMessageBuilder(networkName, discord);
        String banMessage = builder.build("Du wurdest temporär gebannt!", reason, staff, timeText);

        Player online = plugin.getServer().getPlayerExact(targetName);
        if (online != null) {
            online.kickPlayer(banMessage);
        }

        sender.sendMessage(ChatColor.GREEN + targetName + " wurde für " + timeText + " gebannt. "
                + ChatColor.GRAY + "Grund: " + ChatColor.WHITE + reason);
        return true;
    }
}
