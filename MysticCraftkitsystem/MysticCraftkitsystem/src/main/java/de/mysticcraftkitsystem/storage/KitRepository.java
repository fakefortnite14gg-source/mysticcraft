package de.mysticcraftkitsystem.storage;

import de.mysticcraftkitsystem.model.Kit;
import de.mysticcraftkitsystem.model.PlayerKit;
import de.mysticcraftkitsystem.util.ItemSerializer;
import org.bukkit.inventory.ItemStack;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles all persistence for kits, player kits, settings and cooldowns.
 * All methods perform blocking JDBC calls and are intended to be invoked
 * from asynchronous threads (with the exception of {@link #initTables()}
 * and the initial startup load, which run once during plugin enable).
 */
public class KitRepository {

    private final Database database;
    private final Logger logger;

    public KitRepository(Database database, Logger logger) {
        this.database = database;
        this.logger = logger;
    }

    public void initTables() {
        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS kits (
                        name TEXT PRIMARY KEY,
                        items_data TEXT NOT NULL,
                        armor_data TEXT NOT NULL,
                        offhand_data TEXT,
                        created_at INTEGER NOT NULL
                    );
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS settings (
                        key TEXT PRIMARY KEY,
                        value TEXT
                    );
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS player_kits (
                        uuid TEXT PRIMARY KEY,
                        items_data TEXT NOT NULL,
                        armor_data TEXT NOT NULL,
                        offhand_data TEXT,
                        source_kit TEXT,
                        updated_at INTEGER NOT NULL
                    );
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS cooldowns (
                        uuid TEXT PRIMARY KEY,
                        last_used INTEGER NOT NULL
                    );
                    """);
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to initialize database tables.", e);
        }
    }

    // ----------------------------------------------------------------
    // Kits
    // ----------------------------------------------------------------

    public void saveKit(Kit kit) {
        String sql = """
                INSERT INTO kits (name, items_data, armor_data, offhand_data, created_at)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT(name) DO UPDATE SET
                    items_data = excluded.items_data,
                    armor_data = excluded.armor_data,
                    offhand_data = excluded.offhand_data,
                    created_at = excluded.created_at;
                """;
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, kit.getName().toLowerCase());
            statement.setString(2, ItemSerializer.itemsToBase64(kit.getItems()));
            statement.setString(3, ItemSerializer.itemsToBase64(kit.getArmor()));
            statement.setString(4, kit.getOffhand() == null ? null : ItemSerializer.itemToBase64(kit.getOffhand()));
            statement.setLong(5, kit.getCreatedAt());
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to save kit '" + kit.getName() + "'.", e);
        }
    }

    public void deleteKit(String name) {
        String sql = "DELETE FROM kits WHERE name = ?;";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name.toLowerCase());
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to delete kit '" + name + "'.", e);
        }
    }

    public List<Kit> loadAllKits() {
        List<Kit> kits = new ArrayList<>();
        String sql = "SELECT name, items_data, armor_data, offhand_data, created_at FROM kits;";
        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                kits.add(readKit(resultSet));
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to load kits.", e);
        }
        return kits;
    }

    private Kit readKit(ResultSet resultSet) throws SQLException {
        String name = resultSet.getString("name");
        ItemStack[] items = ItemSerializer.itemsFromBase64(resultSet.getString("items_data"));
        ItemStack[] armor = ItemSerializer.itemsFromBase64(resultSet.getString("armor_data"));
        String offhandData = resultSet.getString("offhand_data");
        ItemStack offhand = offhandData == null ? null : ItemSerializer.itemFromBase64(offhandData);
        long createdAt = resultSet.getLong("created_at");
        return new Kit(name, items, armor, offhand, createdAt);
    }

    // ----------------------------------------------------------------
    // Settings
    // ----------------------------------------------------------------

    public void saveSetting(String key, String value) {
        String sql = """
                INSERT INTO settings (key, value) VALUES (?, ?)
                ON CONFLICT(key) DO UPDATE SET value = excluded.value;
                """;
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, key);
            statement.setString(2, value);
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to save setting '" + key + "'.", e);
        }
    }

    public String loadSetting(String key) {
        String sql = "SELECT value FROM settings WHERE key = ?;";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, key);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString("value");
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to load setting '" + key + "'.", e);
        }
        return null;
    }

    // ----------------------------------------------------------------
    // Player kits
    // ----------------------------------------------------------------

    public void savePlayerKit(PlayerKit playerKit) {
        String sql = """
                INSERT INTO player_kits (uuid, items_data, armor_data, offhand_data, source_kit, updated_at)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT(uuid) DO UPDATE SET
                    items_data = excluded.items_data,
                    armor_data = excluded.armor_data,
                    offhand_data = excluded.offhand_data,
                    source_kit = excluded.source_kit,
                    updated_at = excluded.updated_at;
                """;
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, playerKit.getUuid().toString());
            statement.setString(2, ItemSerializer.itemsToBase64(playerKit.getItems()));
            statement.setString(3, ItemSerializer.itemsToBase64(playerKit.getArmor()));
            statement.setString(4, playerKit.getOffhand() == null ? null : ItemSerializer.itemToBase64(playerKit.getOffhand()));
            statement.setString(5, playerKit.getSourceKit());
            statement.setLong(6, playerKit.getUpdatedAt());
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to save personal kit for '" + playerKit.getUuid() + "'.", e);
        }
    }

    public PlayerKit loadPlayerKit(UUID uuid) {
        String sql = "SELECT items_data, armor_data, offhand_data, source_kit, updated_at FROM player_kits WHERE uuid = ?;";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, uuid.toString());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    ItemStack[] items = ItemSerializer.itemsFromBase64(resultSet.getString("items_data"));
                    ItemStack[] armor = ItemSerializer.itemsFromBase64(resultSet.getString("armor_data"));
                    String offhandData = resultSet.getString("offhand_data");
                    ItemStack offhand = offhandData == null ? null : ItemSerializer.itemFromBase64(offhandData);
                    String sourceKit = resultSet.getString("source_kit");
                    long updatedAt = resultSet.getLong("updated_at");
                    return new PlayerKit(uuid, items, armor, offhand, sourceKit, updatedAt);
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to load personal kit for '" + uuid + "'.", e);
        }
        return null;
    }

    /**
     * Deletes all personal player kits for both online and offline players,
     * since this operates directly on the database rather than on currently
     * connected players only.
     *
     * @return the number of rows removed.
     */
    public int deleteAllPlayerKits() {
        String sql = "DELETE FROM player_kits;";
        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement()) {
            return statement.executeUpdate(sql);
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to reset all personal player kits.", e);
            return 0;
        }
    }

    // ----------------------------------------------------------------
    // Cooldowns
    // ----------------------------------------------------------------

    public void saveCooldown(UUID uuid, long timestamp) {
        String sql = """
                INSERT INTO cooldowns (uuid, last_used) VALUES (?, ?)
                ON CONFLICT(uuid) DO UPDATE SET last_used = excluded.last_used;
                """;
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, uuid.toString());
            statement.setLong(2, timestamp);
            statement.executeUpdate();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to save cooldown for '" + uuid + "'.", e);
        }
    }

    public Long loadCooldown(UUID uuid) {
        String sql = "SELECT last_used FROM cooldowns WHERE uuid = ?;";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, uuid.toString());
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getLong("last_used");
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to load cooldown for '" + uuid + "'.", e);
        }
        return null;
    }
}
