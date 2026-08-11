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
            sender.sendMessage(ChatColor.RED + "Dazu hast du keine Berechtigung.");
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage(ChatColor.RED + "Nutzung: /kick <spieler> [grund]");
            return true;
        }

        String targetName = args[0];
        Player target = plugin.getServer().getPlayerExact(targetName);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Spieler ist nicht online.");
            return true;
        }

        String reason = args.length > 1
                ? String.join(" ", Arrays.copyOfRange(args, 1, args.length))
                : "Kein Grund angegeben";
        String staff = sender instanceof Player ? sender.getName() : "Konsole";

        String networkName = plugin.getConfig().getString("kick-message.network-name", "Mystic Craft");
        String discord = plugin.getConfig().getString("kick-message.discord", "discord.gg/gekAgqkVqx");
        KickMessageBuilder builder = new KickMessageBuilder(networkName, discord);
        String kickMessage = builder.build("Du wurdest gekickt!", reason, staff, "");

        target.kickPlayer(kickMessage);
        sender.sendMessage(ChatColor.GREEN + targetName + " wurde gekickt. " + ChatColor.GRAY + "Grund: " + ChatColor.WHITE + reason);
        return true;
    }
}
