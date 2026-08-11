package com.simpleac.anticheat;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;

public class KickCommand implements CommandExecutor {

    private final SimpleAntiCheat plugin;

    public KickCommand(SimpleAntiCheat plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("simpleac.kick")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to do that.");
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage(ChatColor.RED + "Usage: /kick <player> [reason]");
            return true;
        }

        String targetName = args[0];
        Player target = plugin.getServer().getPlayerExact(targetName);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Player is not online.");
            return true;
        }

        String reason = args.length > 1
                ? String.join(" ", Arrays.copyOfRange(args, 1, args.length))
                : "No reason given";
        String staff = sender instanceof Player ? sender.getName() : "Console";

        String networkName = plugin.getConfig().getString("kick-message.network-name", "Mystic Craft");
        String discord = plugin.getConfig().getString("kick-message.discord", "discord.gg/gekAgqkVqx");
        KickMessageBuilder builder = new KickMessageBuilder(networkName, discord);
        String kickMessage = builder.build("You have been kicked!", reason, staff, "");

        target.kickPlayer(kickMessage);
        sender.sendMessage(ChatColor.GREEN + targetName + " has been kicked. "
                + ChatColor.GRAY + "Reason: " + ChatColor.WHITE + reason);
        return true;
    }
}
