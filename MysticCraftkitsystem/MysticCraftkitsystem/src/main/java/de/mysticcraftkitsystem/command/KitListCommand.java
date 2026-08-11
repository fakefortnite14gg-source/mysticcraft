package de.mysticcraftkitsystem.command;

import de.mysticcraftkitsystem.manager.KitManager;
import de.mysticcraftkitsystem.model.Kit;
import de.mysticcraftkitsystem.util.MessageManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.Map;

/**
 * /kitlist - lists all named kits with pagination, showing item counts and
 * whether each kit is the current default/promotion kit.
 */
public class KitListCommand implements CommandExecutor {

    private static final int PAGE_SIZE = 8;

    private final KitManager kitManager;
    private final MessageManager messageManager;

    public KitListCommand(KitManager kitManager, MessageManager messageManager) {
        this.kitManager = kitManager;
        this.messageManager = messageManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mysticcraftkitsystem.admin")) {
            messageManager.send(sender, "no-permission");
            return true;
        }

        List<String> names = kitManager.getKitNames();
        if (names.isEmpty()) {
            sender.sendMessage(messageManager.renderPlain("kit-list-header"));
            messageManager.send(sender, "kit-list-empty");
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

        int totalPages = (int) Math.ceil(names.size() / (double) PAGE_SIZE);
        page = Math.min(page, totalPages);

        sender.sendMessage(messageManager.renderPlain("kit-list-header"));

        int start = (page - 1) * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, names.size());
        String defaultKitName = kitManager.getDefaultKitName();

        for (int i = start; i < end; i++) {
            String name = names.get(i);
            Kit kit = kitManager.getKit(name);
            if (kit == null) {
                continue;
            }
            boolean isDefault = defaultKitName != null && defaultKitName.equalsIgnoreCase(name);
            sender.sendMessage(messageManager.render("kit-list-entry", Map.of(
                    "index", String.valueOf(i + 1),
                    "kit", name,
                    "items", String.valueOf(kit.countNormalItems()),
                    "default", isDefault ? "Yes" : "No"
            )));
        }
        return true;
    }
}
