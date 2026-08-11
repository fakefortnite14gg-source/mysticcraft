package com.simpleac.anticheat;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BanCommand implements CommandExecutor {

    private final SimpleAntiCheat plugin;

    public BanCommand(SimpleAntiCheat plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("simpleac.ban")) {
            sender.sendMessage(ChatColor.RED + "Dazu hast du keine Berechtigung.");
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage(ChatColor.RED + "Nutzung: /ban <spieler> [grund]");
            return true;
        }

        String targetName = args[0];
        String reason = args.length > 1
                ? String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length))
                : "Kein Grund angegeben";
        String staff = sender instanceof Player ? sender.getName() : "Konsole";

        plugin.getBanManager().ban(targetName, reason, staff, -1);

        String networkName = plugin.getConfig().getString("kick-message.network-name", "Mystic Craft");
        String discord = plugin.getConfig().getString("kick-message.discord", "discord.gg/gekAgqkVqx");
        KickMessageBuilder builder = new KickMessageBuilder(networkName, discord);
        String banMessage = builder.build("Du wurdest gebannt!", reason, staff, "Permanent");

        Player online = plugin.getServer().getPlayerExact(targetName);
        if (online != null) {
            online.kickPlayer(banMessage);
        }

        sender.sendMessage(ChatColor.GREEN + targetName + " wurde permanent gebannt. " + ChatColor.GRAY + "Grund: " + ChatColor.WHITE + reason);
        return true;
    }
}
