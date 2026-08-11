package com.simpleac.anticheat;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;

public class BanCommand implements CommandExecutor {

    private final SimpleAntiCheat plugin;

    public BanCommand(SimpleAntiCheat plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("simpleac.ban")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to do that.");
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage(ChatColor.RED + "Usage: /ban <player> [reason]");
            return true;
        }

        String targetName = args[0];
        String reason = args.length > 1
                ? String.join(" ", Arrays.copyOfRange(args, 1, args.length))
                : "No reason given";
        String staff = sender instanceof Player ? sender.getName() : "Console";

        plugin.getBanManager().ban(targetName, reason, staff, -1);

        String networkName = plugin.getConfig().getString("kick-message.network-name", "Mystic Craft");
        String discord = plugin.getConfig().getString("kick-message.discord", "discord.gg/gekAgqkVqx");
        KickMessageBuilder builder = new KickMessageBuilder(networkName, discord);
        String banMessage = builder.build("You have been banned!", reason, staff, "Permanent");

        Player online = plugin.getServer().getPlayerExact(targetName);
        if (online != null) {
            online.kickPlayer(banMessage);
        }

        sender.sendMessage(ChatColor.GREEN + targetName + " has been permanently banned. "
                + ChatColor.GRAY + "Reason: " + ChatColor.WHITE + reason);
        return true;
    }
}
