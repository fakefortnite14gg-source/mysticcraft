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
            sender.sendMessage(ChatColor.RED + "Dazu hast du keine Berechtigung.");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(ChatColor.GOLD + "SimpleAntiCheat " + ChatColor.GRAY
                    + "- Nutzung: /ac <reload|status <spieler>>");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                plugin.reloadConfig();
                sender.sendMessage(ChatColor.GREEN + "SimpleAntiCheat Konfiguration neu geladen.");
            }
            case "status" -> {
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Nutzung: /ac status <spieler>");
                    return true;
                }
                Player target = plugin.getServer().getPlayer(args[1]);
                if (target == null) {
                    sender.sendMessage(ChatColor.RED + "Spieler nicht online.");
                    return true;
                }
                PlayerData data = plugin.getViolationManager().getData(target);
                sender.sendMessage(ChatColor.GOLD + target.getName() + ChatColor.GRAY + " VL: "
                        + ChatColor.WHITE + String.format("%.1f", data.getViolationLevel()));
            }
            default -> sender.sendMessage(ChatColor.RED + "Unbekannter Unterbefehl.");
        }
        return true;
    }
}
