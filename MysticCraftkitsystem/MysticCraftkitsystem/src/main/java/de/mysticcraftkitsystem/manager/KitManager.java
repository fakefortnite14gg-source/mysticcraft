package de.mysticcraftkitsystem.manager;

import de.mysticcraftkitsystem.model.Kit;
import de.mysticcraftkitsystem.storage.KitRepository;
import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Manages admin-defined kit templates (created via /kitcreate) as well as
 * the ad-hoc "personal" template (set via /kitsetmein) and the currently
 * active promotion/default kit (set via /kitsetpromischen).
 * <p>
 * All content is cached in memory after the initial synchronous load on
 * startup; subsequent writes are persisted asynchronously.
 */
public class KitManager {

    private static final Pattern VALID_NAME = Pattern.compile("^[A-Za-z0-9_-]{1,32}$");

    private final Plugin plugin;
    private final KitRepository repository;
    private final Map<String, Kit> kits = new ConcurrentHashMap<>();
    private volatile Kit personalTemplate;
    private volatile String defaultKitName;

    private static final String SETTING_DEFAULT_KIT = "default-kit";

    public KitManager(Plugin plugin, KitRepository repository) {
        this.plugin = plugin;
        this.repository = repository;
    }

    /**
     * Blocking initial load, intended to run once during onEnable.
     */
    public void loadFromDatabase() {
        kits.clear();
        for (Kit kit : repository.loadAllKits()) {
            if (kit.getName().equalsIgnoreCase(Kit.PERSONAL_TEMPLATE_NAME)) {
                personalTemplate = kit;
            } else {
                kits.put(kit.getName().toLowerCase(), kit);
            }
        }
        String storedDefault = repository.loadSetting(SETTING_DEFAULT_KIT);
        this.defaultKitName = (storedDefault == null || storedDefault.isBlank()) ? null : storedDefault;
    }

    public static boolean isValidName(String name) {
        return name != null && VALID_NAME.matcher(name).matches()
                && !name.equalsIgnoreCase(Kit.PERSONAL_TEMPLATE_NAME);
    }

    public boolean exists(String name) {
        return kits.containsKey(name.toLowerCase());
    }

    public Kit getKit(String name) {
        if (name == null) {
            return null;
        }
        return kits.get(name.toLowerCase());
    }

    public List<String> getKitNames() {
        List<String> names = new ArrayList<>(kits.keySet());
        Collections.sort(names);
        return names;
    }

    public List<Kit> getAllKits() {
        return new ArrayList<>(kits.values());
    }

    /**
     * Creates a new named kit from the given captured inventory data.
     *
     * @return true if created, false if a kit with this name already exists.
     */
    public boolean createKit(String name, ItemStack[] items, ItemStack[] armor, ItemStack offhand) {
        String key = name.toLowerCase();
        if (kits.containsKey(key)) {
            return false;
        }
        Kit kit = new Kit(key, items, armor, offhand, System.currentTimeMillis());
        kits.put(key, kit);
        saveAsync(kit);
        return true;
    }

    /**
     * Deletes a named kit. If it was the active default kit, the default is cleared.
     *
     * @return true if a kit was removed.
     */
    public boolean deleteKit(String name) {
        String key = name.toLowerCase();
        Kit removed = kits.remove(key);
        if (removed == null) {
            return false;
        }
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> repository.deleteKit(key));
        if (key.equalsIgnoreCase(defaultKitName)) {
            defaultKitName = null;
            Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> repository.saveSetting(SETTING_DEFAULT_KIT, ""));
        }
        return true;
    }

    /**
     * Sets the ad-hoc personal template captured directly from an admin's inventory.
     */
    public void setPersonalTemplate(ItemStack[] items, ItemStack[] armor, ItemStack offhand) {
        Kit kit = new Kit(Kit.PERSONAL_TEMPLATE_NAME, items, armor, offhand, System.currentTimeMillis());
        this.personalTemplate = kit;
        saveAsync(kit);
    }

    public Kit getPersonalTemplate() {
        return personalTemplate;
    }

    /**
     * Sets a named kit as the active promotion/default kit.
     *
     * @return true if the kit exists and was set as default.
     */
    public boolean setDefaultKit(String name) {
        String key = name.toLowerCase();
        if (!kits.containsKey(key)) {
            return false;
        }
        this.defaultKitName = key;
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> repository.saveSetting(SETTING_DEFAULT_KIT, key));
        return true;
    }

    public String getDefaultKitName() {
        return defaultKitName;
    }

    /**
     * Resolves the kit template that should be used when a player receives
     * a kit for the first time: the named promotion/default kit takes
     * priority; if none is set, the ad-hoc personal template is used.
     */
    public Kit resolveActiveTemplate() {
        if (defaultKitName != null) {
            Kit named = kits.get(defaultKitName.toLowerCase());
            if (named != null) {
                return named;
            }
        }
        return personalTemplate;
    }

    private void saveAsync(Kit kit) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> repository.saveKit(kit));
    }
}
