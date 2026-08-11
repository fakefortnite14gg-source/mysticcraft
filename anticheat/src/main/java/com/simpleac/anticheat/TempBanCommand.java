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
            sender.sendMessage(ChatColor.RED + "You don't have permission to do that.");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /tempban <player> <duration e.g. 1d, 2h30m> [reason]");
            return true;
        }

        String targetName = args[0];
        String durationInput = args[1];
        long durationMillis = DurationParser.parseToMillis(durationInput);

        if (durationMillis <= 0) {
            sender.sendMessage(ChatColor.RED + "Invalid duration. Examples: 30m, 2h, 1d, 1d12h");
            return true;
        }

        String reason = args.length > 2
                ? String.join(" ", Arrays.copyOfRange(args, 2, args.length))
                : "No reason given";
        String staff = sender instanceof Player ? sender.getName() : "Console";

        plugin.getBanManager().ban(targetName, reason, staff, durationMillis);

        String networkName = plugin.getConfig().getString("kick-message.network-name", "Mystic Craft");
        String discord = plugin.getConfig().getString("kick-message.discord", "discord.gg/gekAgqkVqx");
        String timeText = DurationParser.formatRemaining(durationMillis);
        KickMessageBuilder builder = new KickMessageBuilder(networkName, discord);
        String banMessage = builder.build("You have been temporarily banned!", reason, staff, timeText);

        Player online = plugin.getServer().getPlayerExact(targetName);
        if (online != null) {
            online.kickPlayer(banMessage);
        }

        sender.sendMessage(ChatColor.GREEN + targetName + " has been banned for " + timeText + ". "
                + ChatColor.GRAY + "Reason: " + ChatColor.WHITE + reason);
        return true;
    }
}
