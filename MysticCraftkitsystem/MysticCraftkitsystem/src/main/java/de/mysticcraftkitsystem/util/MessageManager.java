package de.mysticcraftkitsystem.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.Plugin;

import java.util.Map;

/**
 * Loads and sends all player-facing messages. All messages are stored in
 * English inside config.yml since the target server is English-speaking.
 * Messages use MiniMessage formatting (e.g. gradients, colors).
 */
public class MessageManager {

    private final Plugin plugin;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    private String prefix;

    public MessageManager(Plugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        FileConfiguration config = plugin.getConfig();
        this.prefix = config.getString("messages.prefix", "");
    }

    private String raw(String key) {
        String value = plugin.getConfig().getString("messages." + key);
        if (value == null) {
            return "<red>Missing message: " + key + "</red>";
        }
        return value;
    }

    public Component render(String key, Map<String, String> placeholders) {
        String message = raw(key);
        if (placeholders != null) {
            for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                message = message.replace("%" + entry.getKey() + "%", entry.getValue());
            }
        }
        return miniMessage.deserialize(prefix + message);
    }

    public Component renderPlain(String key) {
        return render(key, null);
    }

    public void send(CommandSender sender, String key) {
        sender.sendMessage(renderPlain(key));
    }

    public void send(CommandSender sender, String key, Map<String, String> placeholders) {
        sender.sendMessage(render(key, placeholders));
    }

    public Component miniMessage(String raw) {
        return miniMessage.deserialize(raw);
    }
}
