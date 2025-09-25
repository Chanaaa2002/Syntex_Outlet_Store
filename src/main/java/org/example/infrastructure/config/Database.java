package org.example.infrastructure.config;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Database {
    private static SimpleDataSource staticDataSource;
    private SimpleDataSource instanceDataSource;

    // Static initialization for production use
    static {
        try (InputStream input = Database.class
                .getClassLoader()
                .getResourceAsStream("application.properties")) {

            Properties props = new Properties();
            if (input != null) {
                props.load(input);
                String jdbcUrl = props.getProperty("db.url");
                String username = props.getProperty("db.username");
                String password = props.getProperty("db.password");

                if (jdbcUrl != null && username != null && password != null) {
                    staticDataSource = new SimpleDataSource(jdbcUrl, username, password);
                }
            }
        } catch (IOException e) {
            // Ignore for testing scenarios where properties file might not exist
            System.out.println("Could not load application.properties: " + e.getMessage());
        }
    }

    // Default constructor for production use (uses static datasource)
    public Database() {
        this.instanceDataSource = staticDataSource;
    }

    // Constructor for testing with custom connection parameters
    public Database(String jdbcUrl, String username, String password) {
        this.instanceDataSource = new SimpleDataSource(jdbcUrl, username, password);
    }

    public Connection getConnection() throws SQLException {
        if (instanceDataSource == null) {
            throw new SQLException("Database not properly initialized");
        }
        return instanceDataSource.getConnection();
    }

    public DataSource getDataSource() {
        return instanceDataSource;
    }

    // Simple DataSource implementation
    public static class SimpleDataSource implements DataSource {
        private final String jdbcUrl;
        private final String username;
        private final String password;

        public SimpleDataSource(String jdbcUrl, String username, String password) {
            this.jdbcUrl = jdbcUrl;
            this.username = username;
            this.password = password;
        }

        @Override
        public Connection getConnection() throws SQLException {
            return DriverManager.getConnection(jdbcUrl, username, password);
        }

        @Override
        public Connection getConnection(String username, String password) throws SQLException {
            return DriverManager.getConnection(jdbcUrl, username, password);
        }

        // Required DataSource interface methods (minimal implementation)
        @Override
        public <T> T unwrap(Class<T> iface) throws SQLException {
            throw new SQLException("Not supported");
        }

        @Override
        public boolean isWrapperFor(Class<?> iface) throws SQLException {
            return false;
        }

        @Override
        public java.io.PrintWriter getLogWriter() throws SQLException {
            return null;
        }

        @Override
        public void setLogWriter(java.io.PrintWriter out) throws SQLException {
            // Not implemented
        }

        @Override
        public void setLoginTimeout(int seconds) throws SQLException {
            // Not implemented
        }

        @Override
        public int getLoginTimeout() throws SQLException {
            return 0;
        }

        @Override
        public java.util.logging.Logger getParentLogger() {
            return java.util.logging.Logger.getLogger("Database");
        }
    }
}