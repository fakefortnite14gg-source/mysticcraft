package de.mysticcraftkitsystem.manager;

import de.mysticcraftkitsystem.model.Kit;
import de.mysticcraftkitsystem.model.PlayerKit;
import de.mysticcraftkitsystem.storage.KitRepository;
import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages each player's personal kit instance: a copy of an admin-defined
 * kit template whose normal items a player may rearrange, but never add
 * to, remove from, or otherwise alter.
 */
public class PlayerKitManager {

    private final Plugin plugin;
    private final KitRepository repository;
    private final KitManager kitManager;
    private final Map<UUID, PlayerKit> cache = new ConcurrentHashMap<>();

    public PlayerKitManager(Plugin plugin, KitRepository repository, KitManager kitManager) {
        this.plugin = plugin;
        this.repository = repository;
        this.kitManager = kitManager;
    }

    /**
     * Returns the cached personal kit if present, otherwise loads it
     * synchronously from the database (blocking, intended for use from
     * command execution which is inherently synchronous and infrequent).
     */
    public PlayerKit getPlayerKit(UUID uuid) {
        PlayerKit cached = cache.get(uuid);
        if (cached != null) {
            return cached;
        }
        PlayerKit loaded = repository.loadPlayerKit(uuid);
        if (loaded != null) {
            cache.put(uuid, loaded);
        }
        return loaded;
    }

    /**
     * Ensures a personal kit exists for the given player, creating one from
     * the currently active default/promotion kit template if necessary.
     *
     * @return the player's personal kit, or null if no default template is configured.
     */
    public PlayerKit ensurePlayerKit(UUID uuid) {
        PlayerKit existing = getPlayerKit(uuid);
        if (existing != null) {
            return existing;
        }
        Kit template = kitManager.resolveActiveTemplate();
        if (template == null) {
            return null;
        }
        PlayerKit created = PlayerKit.fromKit(uuid, template);
        cache.put(uuid, created);
        saveAsync(created);
        return created;
    }

    /**
     * Updates the arrangement of a player's normal kit items. The caller is
     * responsible for verifying that the new arrangement contains exactly
     * the same items as before (no additions, removals, or duplicates).
     */
    public void updateLayout(UUID uuid, ItemStack[] newItems) {
        PlayerKit playerKit = cache.get(uuid);
        if (playerKit == null) {
            playerKit = repository.loadPlayerKit(uuid);
        }
        if (playerKit == null) {
            return;
        }
        playerKit.setItems(newItems);
        playerKit.setUpdatedAt(System.currentTimeMillis());
        cache.put(uuid, playerKit);
        saveAsync(playerKit);
    }

    /**
     * Removes all personal player kits for both online and offline players
     * by operating directly on the database, then clears the in-memory cache.
     *
     * @return the number of personal kits removed.
     */
    public int resetAll() {
        int removed = repository.deleteAllPlayerKits();
        cache.clear();
        return removed;
    }

    public void invalidate(UUID uuid) {
        cache.remove(uuid);
    }

    private void saveAsync(PlayerKit playerKit) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> repository.savePlayerKit(playerKit));
    }
}
