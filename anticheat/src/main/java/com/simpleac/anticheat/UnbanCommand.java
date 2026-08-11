package com.simpleac.anticheat;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class UnbanCommand implements CommandExecutor {

    private final SimpleAntiCheat plugin;

    public UnbanCommand(SimpleAntiCheat plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("simpleac.ban")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to do that.");
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage(ChatColor.RED + "Usage: /unban <player>");
            return true;
        }

        String targetName = args[0];
        if (!plugin.getBanManager().isBanned(targetName)) {
            sender.sendMessage(ChatColor.RED + targetName + " is not banned.");
            return true;
        }

        plugin.getBanManager().unban(targetName);
        sender.sendMessage(ChatColor.GREEN + targetName + " has been unbanned.");
        return true;
    }
}
