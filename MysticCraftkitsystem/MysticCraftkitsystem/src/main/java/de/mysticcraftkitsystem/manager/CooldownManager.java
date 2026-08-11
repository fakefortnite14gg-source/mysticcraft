package de.mysticcraftkitsystem.manager;

import de.mysticcraftkitsystem.storage.KitRepository;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks the cooldown between successive uses of /kit. Cooldown state is
 * cached in memory and persisted to the database so it survives restarts.
 */
public class CooldownManager {

    private final Plugin plugin;
    private final KitRepository repository;
    private final Map<UUID, Long> cache = new ConcurrentHashMap<>();

    public CooldownManager(Plugin plugin, KitRepository repository) {
        this.plugin = plugin;
        this.repository = repository;
    }

    private long lastUsed(UUID uuid) {
        Long cached = cache.get(uuid);
        if (cached != null) {
            return cached;
        }
        Long stored = repository.loadCooldown(uuid);
        long value = stored == null ? 0L : stored;
        cache.put(uuid, value);
        return value;
    }

    /**
     * @return the remaining cooldown in seconds, or 0 if the player may act now.
     */
    public long getRemainingSeconds(UUID uuid, int cooldownSeconds) {
        if (cooldownSeconds <= 0) {
            return 0;
        }
        long elapsedMillis = System.currentTimeMillis() - lastUsed(uuid);
        long remainingMillis = (cooldownSeconds * 1000L) - elapsedMillis;
        if (remainingMillis <= 0) {
            return 0;
        }
        return (remainingMillis + 999) / 1000;
    }

    public void markUsed(UUID uuid) {
        long now = System.currentTimeMillis();
        cache.put(uuid, now);
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> repository.saveCooldown(uuid, now));
    }
}
