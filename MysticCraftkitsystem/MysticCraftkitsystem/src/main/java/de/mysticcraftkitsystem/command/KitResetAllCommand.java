package de.mysticcraftkitsystem.command;

import de.mysticcraftkitsystem.manager.PlayerKitManager;
import de.mysticcraftkitsystem.util.MessageManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

/**
 * /kitresetall [confirm] - resets ALL personal player kits, both online and
 * offline, by operating directly on the database rather than iterating only
 * over currently connected players. Named kit templates and the
 * default/promotion kit setting are never affected.
 */
public class KitResetAllCommand implements CommandExecutor, TabCompleter {

    private final Plugin plugin;
    private final PlayerKitManager playerKitManager;
    private final MessageManager messageManager;

    public KitResetAllCommand(Plugin plugin, PlayerKitManager playerKitManager, MessageManager messageManager) {
        this.plugin = plugin;
        this.playerKitManager = playerKitManager;
        this.messageManager = messageManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mysticcraftkitsystem.admin")) {
            messageManager.send(sender, "no-permission");
            return true;
        }

        FileConfiguration config = plugin.getConfig();
        boolean requireConfirm = config.getBoolean("kit.require-confirmation-for-reset-all", true);
        boolean confirmed = args.length >= 1 && args[0].equalsIgnoreCase("confirm");

        if (requireConfirm && !confirmed) {
            messageManager.send(sender, "reset-confirm");
            return true;
        }

        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            int removed = playerKitManager.resetAll();
            Bukkit.getScheduler().runTask(plugin, () ->
                    messageManager.send(sender, "kit-reset-all", Map.of("amount", String.valueOf(removed))));
        });

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, String[] args) {
        if (args.length == 1 && "confirm".startsWith(args[0].toLowerCase())) {
            return List.of("confirm");
        }
        return List.of();
    }
}
