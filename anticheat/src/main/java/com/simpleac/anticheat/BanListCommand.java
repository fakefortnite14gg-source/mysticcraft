package com.simpleac.anticheat;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.List;

public class BanListCommand implements CommandExecutor {

    private static final int PAGE_SIZE = 8;

    private final SimpleAntiCheat plugin;

    public BanListCommand(SimpleAntiCheat plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("simpleac.ban")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to do that.");
            return true;
        }

        List<BanEntry> bans = plugin.getBanManager().getAllBans();
        bans.sort((a, b) -> Long.compare(b.getBannedAt(), a.getBannedAt()));

        if (bans.isEmpty()) {
            sender.sendMessage(ChatColor.GRAY + "There are currently no active bans.");
            return true;
        }

        int page = 1;
        if (args.length >= 1) {
            try {
                page = Math.max(1, Integer.parseInt(args[0]));
            } catch (NumberFormatException ignored) {
                page = 1;
            }
        }

        int totalPages = (int) Math.ceil(bans.size() / (double) PAGE_SIZE);
        if (page > totalPages) {
            page = totalPages;
        }

        int start = (page - 1) * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, bans.size());

        sender.sendMessage(ChatColor.DARK_GRAY + "" + ChatColor.STRIKETHROUGH + "━━━━━━━━━━━━━━━━━━━━");
        sender.sendMessage(ChatColor.LIGHT_PURPLE + "Ban list " + ChatColor.GRAY
                + "(page " + page + "/" + totalPages + ", " + bans.size() + " total)");
        sender.sendMessage("");

        for (int i = start; i < end; i++) {
            BanEntry ban = bans.get(i);
            String timeLeft = ban.isPermanent()
                    ? "Permanent"
                    : DurationParser.formatRemaining(ban.getExpiresAt() - System.currentTimeMillis()) + " left";

            sender.sendMessage(ChatColor.YELLOW + ban.getPlayerName() + ChatColor.GRAY + " - "
                    + ChatColor.WHITE + ban.getReason());
            sender.sendMessage(ChatColor.GRAY + "  Staff: " + ChatColor.LIGHT_PURPLE + ban.getStaff()
                    + ChatColor.GRAY + " | Time: " + ChatColor.YELLOW + timeLeft);
        }

        sender.sendMessage("");
        if (totalPages > 1) {
            sender.sendMessage(ChatColor.GRAY + "Use /banlist <page> to view another page.");
        }
        sender.sendMessage(ChatColor.DARK_GRAY + "" + ChatColor.STRIKETHROUGH + "━━━━━━━━━━━━━━━━━━━━");
        return true;
    }
}
