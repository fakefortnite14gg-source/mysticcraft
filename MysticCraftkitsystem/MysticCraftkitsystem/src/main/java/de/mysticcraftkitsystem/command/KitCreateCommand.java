package de.mysticcraftkitsystem.command;

import de.mysticcraftkitsystem.manager.KitManager;
import de.mysticcraftkitsystem.util.InventoryUtils;
import de.mysticcraftkitsystem.util.MessageManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

/**
 * /kitcreate <name> - creates a new named kit template from the admin's
 * current inventory (normal items, armor, offhand), preserving all item data.
 */
public class KitCreateCommand implements CommandExecutor {

    private final KitManager kitManager;
    private final MessageManager messageManager;

    public KitCreateCommand(KitManager kitManager, MessageManager messageManager) {
        this.kitManager = kitManager;
        this.messageManager = messageManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            messageManager.send(sender, "player-only");
            return true;
        }
        if (!player.hasPermission("mysticcraftkitsystem.admin")) {
            messageManager.send(player, "no-permission");
            return true;
        }
        if (args.length != 1) {
            messageManager.send(player, "usage", Map.of("usage", "/kitcreate <name>"));
            return true;
        }

        String name = args[0];
        if (!KitManager.isValidName(name)) {
            messageManager.send(player, "invalid-kit-name");
            return true;
        }
        if (kitManager.exists(name)) {
            messageManager.send(player, "kit-already-exists", Map.of("kit", name));
            return true;
        }

        boolean created = kitManager.createKit(
                name,
                InventoryUtils.captureItems(player),
                InventoryUtils.captureArmor(player),
                InventoryUtils.captureOffhand(player)
        );

        if (created) {
            messageManager.send(player, "kit-created", Map.of("kit", name));
        } else {
            messageManager.send(player, "kit-already-exists", Map.of("kit", name));
        }
        return true;
    }
}
