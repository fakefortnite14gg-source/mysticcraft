package de.mysticcraftkitsystem.command;

import de.mysticcraftkitsystem.gui.KitSortGUI;
import de.mysticcraftkitsystem.manager.PlayerKitManager;
import de.mysticcraftkitsystem.util.MessageManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /kitedit - opens the kit sorting GUI. This does NOT allow the player to
 * change the contents of their kit; it only lets them rearrange the
 * position of the normal items they already have.
 */
public class KitEditCommand implements CommandExecutor {

    private final PlayerKitManager playerKitManager;
    private final MessageManager messageManager;

    public KitEditCommand(PlayerKitManager playerKitManager, MessageManager messageManager) {
        this.playerKitManager = playerKitManager;
        this.messageManager = messageManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            messageManager.send(sender, "player-only");
            return true;
        }
        if (!player.hasPermission("mysticcraftkitsystem.kit")) {
            messageManager.send(player, "no-permission");
            return true;
        }

        KitSortGUI.open(player, playerKitManager, messageManager);
        return true;
    }
}
