package com.canadaeats;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens connections to the Canada Eats Oracle database (STATS_DB).
 *
 * The defaults match our grant script. If your Oracle setup is different,
 * create src/main/resources/db.properties with db.url, db.user and
 * db.password. Do not commit that file.
 *
 * @author Philip Boyd
 */
public final class DatabaseConnection {

    private static final String DEFAULT_URL = "jdbc:oracle:thin:@localhost:1521/orcl";
    private static final String DEFAULT_USER = "STATS_DB";
    private static final String DEFAULT_PASSWORD = "STATS_DBPwd";

    private static final Properties SETTINGS = loadSettings();

    private DatabaseConnection() {
        // Utility class, no instances
    }

    /**
     * Returns a new connection. Close it with try-with-resources.
     */
    
public static Connection getConnection() throws SQLException {

    // Load Oracle JDBC driver
    try {
        Class.forName("oracle.jdbc.OracleDriver");
    } catch (ClassNotFoundException e) {
        throw new SQLException("Oracle JDBC driver not found.", e);
    }

    return DriverManager.getConnection(
            SETTINGS.getProperty("db.url", DEFAULT_URL),
            SETTINGS.getProperty("db.user", DEFAULT_USER),
            SETTINGS.getProperty("db.password", DEFAULT_PASSWORD));
}
    private static Properties loadSettings() {
        Properties props = new Properties();
        try (InputStream in = DatabaseConnection.class.getResourceAsStream("/db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            System.err.println("Could not read db.properties, using the default settings.");
        }
        return props;
    }
}
