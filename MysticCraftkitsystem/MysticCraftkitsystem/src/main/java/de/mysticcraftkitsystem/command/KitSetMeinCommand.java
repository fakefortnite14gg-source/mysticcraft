package de.mysticcraftkitsystem.command;

import de.mysticcraftkitsystem.manager.KitManager;
import de.mysticcraftkitsystem.manager.PlayerKitManager;
import de.mysticcraftkitsystem.util.MessageManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * /kitsetmein <name> - sets an existing named kit (created via /kitcreate)
 * as THE kit for every player on the server.
 * <p>
 * This does two things:
 * 1. Makes the given kit the active promotion/default template, so any
 *    player without a personal kit yet (including new players) receives it
 *    the first time they use /kit.
 * 2. Immediately resets every existing personal kit - both online and
 *    offline players - so that every player's next /kit gives them this
 *    kit, and /kitedit lets them sort this kit's items.
 */
public class KitSetMeinCommand implements CommandExecutor, TabCompleter {

    private final Plugin plugin;
    private final KitManager kitManager;
    private final PlayerKitManager playerKitManager;
    private final MessageManager messageManager;

    public KitSetMeinCommand(Plugin plugin, KitManager kitManager, PlayerKitManager playerKitManager, MessageManager messageManager) {
        this.plugin = plugin;
        this.kitManager = kitManager;
        this.playerKitManager = playerKitManager;
        this.messageManager = messageManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mysticcraftkitsystem.admin")) {
            messageManager.send(sender, "no-permission");
            return true;
        }
        if (args.length != 1) {
            messageManager.send(sender, "usage", Map.of("usage", "/kitsetmein <name>"));
            return true;
        }

        String name = args[0];
        if (!kitManager.exists(name)) {
            messageManager.send(sender, "kit-not-found", Map.of("kit", name));
            return true;
        }

        // Make this kit the global default template used for new/unassigned players.
        kitManager.setDefaultKit(name);

        // Reset every player's existing personal kit (online + offline) so that
        // everyone's /kit and /kitedit immediately use the new kit's contents.
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            int removed = playerKitManager.resetAll();
            Bukkit.getScheduler().runTask(plugin, () ->
                    messageManager.send(sender, "kit-set-global", Map.of(
                            "kit", name,
                            "amount", String.valueOf(removed)
                    )));
        });

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, String[] args) {
        if (args.length == 1) {
            List<String> matches = new ArrayList<>();
            for (String kitName : kitManager.getKitNames()) {
                if (kitName.startsWith(args[0].toLowerCase())) {
                    matches.add(kitName);
                }
            }
            return matches;
        }
        return List.of();
    }
}
