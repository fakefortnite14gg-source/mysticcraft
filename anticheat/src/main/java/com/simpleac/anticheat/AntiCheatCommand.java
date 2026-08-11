package com.simpleac.anticheat;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class AntiCheatCommand implements CommandExecutor {

    private final SimpleAntiCheat plugin;

    public AntiCheatCommand(SimpleAntiCheat plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("simpleac.admin")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to do that.");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(ChatColor.GOLD + plugin.getPluginName() + " " + ChatColor.GRAY
                    + "- Usage: /ac <reload|status <player>>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                plugin.reloadConfig();
                sender.sendMessage(ChatColor.GREEN + plugin.getPluginName() + " configuration reloaded.");
            }
            case "status" -> {
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /ac status <player>");
                    return true;
                }
                Player target = plugin.getServer().getPlayer(args[1]);
                if (target == null) {
                    sender.sendMessage(ChatColor.RED + "Player is not online.");
                    return true;
                }
                PlayerData data = plugin.getViolationManager().getData(target);
                sender.sendMessage(ChatColor.GOLD + target.getName() + ChatColor.GRAY + " VL: "
                        + ChatColor.WHITE + String.format("%.1f", data.getViolationLevel()));
            }
            default -> sender.sendMessage(ChatColor.RED + "Unknown subcommand.");
        }
        return true;
    }
}
