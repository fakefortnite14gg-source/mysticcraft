package de.mysticcraftkitsystem.command;

import de.mysticcraftkitsystem.manager.KitManager;
import de.mysticcraftkitsystem.util.MessageManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * /kitsetpromischen <name> - sets the given named kit as the current
 * promotion/default kit. This is the kit used to initialize a player's
 * personal kit the first time they use /kit.
 */
public class KitSetPromischenCommand implements CommandExecutor, TabCompleter {

    private final KitManager kitManager;
    private final MessageManager messageManager;

    public KitSetPromischenCommand(KitManager kitManager, MessageManager messageManager) {
        this.kitManager = kitManager;
        this.messageManager = messageManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mysticcraftkitsystem.admin")) {
            messageManager.send(sender, "no-permission");
            return true;
        }
        if (args.length != 1) {
            messageManager.send(sender, "usage", Map.of("usage", "/kitsetpromischen <name>"));
            return true;
        }

        String name = args[0];
        if (!kitManager.exists(name)) {
            messageManager.send(sender, "kit-not-found", Map.of("kit", name));
            return true;
        }

        kitManager.setDefaultKit(name);
        messageManager.send(sender, "default-kit-set", Map.of("kit", name));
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
        return List.of();
    }
}
