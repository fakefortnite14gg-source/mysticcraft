package de.mysticcraftkitsystem.command;

import de.mysticcraftkitsystem.manager.KitManager;
import de.mysticcraftkitsystem.util.MessageManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * /kitdelete <name> [confirm] - deletes a named kit. If
 * kit.require-confirmation-for-delete is enabled in config.yml, a second
 * confirmation argument is required.
 */
public class KitDeleteCommand implements CommandExecutor, TabCompleter {

    private final Plugin plugin;
    private final KitManager kitManager;
    private final MessageManager messageManager;

    public KitDeleteCommand(Plugin plugin, KitManager kitManager, MessageManager messageManager) {
        this.plugin = plugin;
        this.kitManager = kitManager;
        this.messageManager = messageManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mysticcraftkitsystem.admin")) {
            messageManager.send(sender, "no-permission");
            return true;
        }
        if (args.length < 1) {
            messageManager.send(sender, "usage", Map.of("usage", "/kitdelete <name>"));
            return true;
        }

        String name = args[0];
        if (!kitManager.exists(name)) {
            messageManager.send(sender, "kit-not-found", Map.of("kit", name));
            return true;
        }

        FileConfiguration config = plugin.getConfig();
        boolean requireConfirm = config.getBoolean("kit.require-confirmation-for-delete", false);
        boolean confirmed = args.length >= 2 && args[1].equalsIgnoreCase("confirm");

        if (requireConfirm && !confirmed) {
            messageManager.send(sender, "delete-confirm", Map.of("kit", name));
            return true;
        }

        kitManager.deleteKit(name);
        messageManager.send(sender, "kit-deleted", Map.of("kit", name));
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, String[] args) {
        if (args.length == 1) {
            List<String> matches = new ArrayList<>();
            for (String name : kitManager.getKitNames()) {
                if (name.startsWith(args[0].toLowerCase())) {
                    matches.add(name);
                }
            }
            return matches;
        }
        if (args.length == 2) {
            List<String> matches = new ArrayList<>();
            if ("confirm".startsWith(args[1].toLowerCase())) {
                matches.add("confirm");
            }
            return matches;
        }
        return List.of();
    }
}
