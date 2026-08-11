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
            sender.sendMessage(ChatColor.RED + "Dazu hast du keine Berechtigung.");
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage(ChatColor.RED + "Nutzung: /unban <spieler>");
            return true;
        }

        String targetName = args[0];
        if (!plugin.getBanManager().isBanned(targetName)) {
            sender.sendMessage(ChatColor.RED + targetName + " ist nicht gebannt.");
            return true;
        }

        plugin.getBanManager().unban(targetName);
        sender.sendMessage(ChatColor.GREEN + targetName + " wurde entbannt.");
        return true;
    }
}
