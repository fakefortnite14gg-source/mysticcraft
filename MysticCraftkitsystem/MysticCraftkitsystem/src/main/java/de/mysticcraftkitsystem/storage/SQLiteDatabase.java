package de.mysticcraftkitsystem.storage;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * SQLite-backed {@link Database} implementation. A single persistent
 * connection is kept open for the lifetime of the plugin, since SQLite
 * connections are cheap to hold and file-based access does not need pooling
 * for this plugin's workload.
 */
public class SQLiteDatabase implements Database {

    private final File dataFolder;
    private final String fileName;
    private Connection connection;

    public SQLiteDatabase(File dataFolder, String fileName) {
        this.dataFolder = dataFolder;
        this.fileName = fileName;
    }

    @Override
    public void connect() throws SQLException {
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found.", e);
        }
        File dbFile = new File(dataFolder, fileName);
        connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON;");
            statement.execute("PRAGMA journal_mode = WAL;");
        }
    }

    @Override
    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connect();
        }
        return connection;
    }

    @Override
    public void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
                // Nothing meaningful to do on shutdown if this fails.
            }
        }
    }
}
