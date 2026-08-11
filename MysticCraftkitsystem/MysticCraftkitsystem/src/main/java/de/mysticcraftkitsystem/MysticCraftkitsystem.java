package de.mysticcraftkitsystem;

import de.mysticcraftkitsystem.command.KitCommand;
import de.mysticcraftkitsystem.command.KitCreateCommand;
import de.mysticcraftkitsystem.command.KitDeleteCommand;
import de.mysticcraftkitsystem.command.KitEditCommand;
import de.mysticcraftkitsystem.command.KitListCommand;
import de.mysticcraftkitsystem.command.KitResetAllCommand;
import de.mysticcraftkitsystem.command.KitSetMeinCommand;
import de.mysticcraftkitsystem.command.KitSetPromischenCommand;
import de.mysticcraftkitsystem.listener.KitInventoryListener;
import de.mysticcraftkitsystem.manager.CooldownManager;
import de.mysticcraftkitsystem.manager.KitManager;
import de.mysticcraftkitsystem.manager.PlayerKitManager;
import de.mysticcraftkitsystem.storage.Database;
import de.mysticcraftkitsystem.storage.KitRepository;
import de.mysticcraftkitsystem.storage.SQLiteDatabase;
import de.mysticcraftkitsystem.util.MessageManager;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Entry point of the MysticCraftkitsystem plugin.
 * <p>
 * Admins define kits (contents, armor, offhand). Players may only rearrange
 * the position of their assigned kit's normal items; they can never add,
 * remove, or otherwise alter the kit's contents.
 */
public final class MysticCraftkitsystem extends JavaPlugin {

    private Database database;
    private KitRepository kitRepository;
    private KitManager kitManager;
    private PlayerKitManager playerKitManager;
    private CooldownManager cooldownManager;
    private MessageManager messageManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.messageManager = new MessageManager(this);

        this.database = new SQLiteDatabase(getDataFolder(), getConfig().getString("storage.file", "data.db"));
        try {
            database.connect();
        } catch (Exception e) {
            getLogger().severe("Failed to connect to the database: " + e.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.kitRepository = new KitRepository(database, getLogger());
        kitRepository.initTables();

        this.kitManager = new KitManager(this, kitRepository);
        kitManager.loadFromDatabase();

        this.playerKitManager = new PlayerKitManager(this, kitRepository, kitManager);
        this.cooldownManager = new CooldownManager(this, kitRepository);

        registerCommands();
        registerListeners();

        getLogger().info("MysticCraftkitsystem has been enabled with " + kitManager.getKitNames().size() + " kit(s) loaded.");
    }

    @Override
    public void onDisable() {
        if (database != null) {
            database.close();
        }
        getLogger().info("MysticCraftkitsystem has been disabled and all data has been saved.");
    }

    private void registerCommands() {
        getCommand("kit").setExecutor(new KitCommand(this, playerKitManager, cooldownManager, messageManager));
        getCommand("kitedit").setExecutor(new KitEditCommand(playerKitManager, messageManager));

        KitSetMeinCommand setMeinCommand = new KitSetMeinCommand(this, kitManager, playerKitManager, messageManager);
        getCommand("kitsetmein").setExecutor(setMeinCommand);
        getCommand("kitsetmein").setTabCompleter(setMeinCommand);

        getCommand("kitcreate").setExecutor(new KitCreateCommand(kitManager, messageManager));

        KitDeleteCommand deleteCommand = new KitDeleteCommand(this, kitManager, messageManager);
        getCommand("kitdelete").setExecutor(deleteCommand);
        getCommand("kitdelete").setTabCompleter(deleteCommand);

        KitSetPromischenCommand promischenCommand = new KitSetPromischenCommand(kitManager, messageManager);
        getCommand("kitsetpromischen").setExecutor(promischenCommand);
        getCommand("kitsetpromischen").setTabCompleter(promischenCommand);

        getCommand("kitlist").setExecutor(new KitListCommand(kitManager, messageManager));

        KitResetAllCommand resetAllCommand = new KitResetAllCommand(this, playerKitManager, messageManager);
        getCommand("kitresetall").setExecutor(resetAllCommand);
        getCommand("kitresetall").setTabCompleter(resetAllCommand);
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(
                new KitInventoryListener(this, playerKitManager, messageManager), this);
    }

    public KitManager getKitManager() {
        return kitManager;
    }

    public PlayerKitManager getPlayerKitManager() {
        return playerKitManager;
    }

    public MessageManager getMessageManager() {
        return messageManager;
    }
}
