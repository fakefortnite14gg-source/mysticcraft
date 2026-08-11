package com.simpleac.anticheat;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Verwaltet dauerhafte und temporäre Bans, persistiert in bans.yml.
 * Key ist der Spielername in Kleinbuchstaben.
 */
public class BanManager {

    private final SimpleAntiCheat plugin;
    private final File file;
    private final Map<String, BanEntry> bans = new HashMap<>();

    public BanManager(SimpleAntiCheat plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "bans.yml");
        load();
    }

    private void load() {
        if (!file.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        if (yaml.getConfigurationSection("bans") == null) {
            return;
        }
        for (String key : yaml.getConfigurationSection("bans").getKeys(false)) {
            String path = "bans." + key + ".";
            String reason = yaml.getString(path + "reason", "Kein Grund angegeben");
            String staff = yaml.getString(path + "staff", "Unbekannt");
            long bannedAt = yaml.getLong(path + "banned-at", System.currentTimeMillis());
            long expiresAt = yaml.getLong(path + "expires-at", -1);
            bans.put(key, new BanEntry(key, reason, staff, bannedAt, expiresAt));
        }
    }

    private void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (BanEntry entry : bans.values()) {
            String path = "bans." + entry.getPlayerName() + ".";
            yaml.set(path + "reason", entry.getReason());
            yaml.set(path + "staff", entry.getStaff());
            yaml.set(path + "banned-at", entry.getBannedAt());
            yaml.set(path + "expires-at", entry.getExpiresAt());
        }
        try {
            if (!plugin.getDataFolder().exists()) {
                plugin.getDataFolder().mkdirs();
            }
            yaml.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("Konnte bans.yml nicht speichern: " + e.getMessage());
        }
    }

    /**
     * @param durationMillis -1 für permanenten Ban
     */
    public void ban(String playerName, String reason, String staff, long durationMillis) {
        long now = System.currentTimeMillis();
        long expiresAt = durationMillis < 0 ? -1 : now + durationMillis;
        BanEntry entry = new BanEntry(playerName.toLowerCase(), reason, staff, now, expiresAt);
        bans.put(playerName.toLowerCase(), entry);
        save();
    }

    public void unban(String playerName) {
        bans.remove(playerName.toLowerCase());
        save();
    }

    public BanEntry getBan(String playerName) {
        BanEntry entry = bans.get(playerName.toLowerCase());
        if (entry == null) {
            return null;
        }
        if (entry.isExpired()) {
            bans.remove(playerName.toLowerCase());
            save();
            return null;
        }
        return entry;
    }

    public boolean isBanned(String playerName) {
        return getBan(playerName) != null;
    }
}
