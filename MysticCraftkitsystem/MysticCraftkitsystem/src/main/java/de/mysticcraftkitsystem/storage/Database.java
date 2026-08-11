package de.mysticcraftkitsystem.storage;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Generic contract for the underlying storage connection.
 */
public interface Database {

    void connect() throws SQLException;

    void close();

    Connection getConnection() throws SQLException;
}
