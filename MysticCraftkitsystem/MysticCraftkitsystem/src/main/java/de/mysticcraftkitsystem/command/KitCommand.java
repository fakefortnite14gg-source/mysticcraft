package de.mysticcraftkitsystem.command;

import de.mysticcraftkitsystem.manager.CooldownManager;
import de.mysticcraftkitsystem.manager.PlayerKitManager;
import de.mysticcraftkitsystem.model.PlayerKit;
import de.mysticcraftkitsystem.util.InventoryUtils;
import de.mysticcraftkitsystem.util.MessageManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Map;

/**
 * /kit - gives the executing player their personal kit, creating one from
 * the active default/promotion kit template on first use if necessary.
 */
public class KitCommand implements CommandExecutor {

    private final Plugin plugin;
    private final PlayerKitManager playerKitManager;
    private final CooldownManager cooldownManager;
    private final MessageManager messageManager;

    public KitCommand(Plugin plugin, PlayerKitManager playerKitManager, CooldownManager cooldownManager, MessageManager messageManager) {
        this.plugin = plugin;
        this.playerKitManager = playerKitManager;
        this.cooldownManager = cooldownManager;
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

        FileConfiguration config = plugin.getConfig();
        int cooldownSeconds = config.getInt("kit.cooldown-seconds", 0);
        long remaining = cooldownManager.getRemainingSeconds(player.getUniqueId(), cooldownSeconds);
        if (remaining > 0) {
            messageManager.send(player, "cooldown", Map.of("time", remaining + "s"));
            return true;
        }

        PlayerKit playerKit = playerKitManager.ensurePlayerKit(player.getUniqueId());
        if (playerKit == null) {
            messageManager.send(player, "no-personal-kit");
            return true;
        }

        InventoryUtils.applyToPlayer(player, playerKit.getItems(), playerKit.getArmor(), playerKit.getOffhand());
        cooldownManager.markUsed(player.getUniqueId());
        messageManager.send(player, "kit-given");
        return true;
    }
}
