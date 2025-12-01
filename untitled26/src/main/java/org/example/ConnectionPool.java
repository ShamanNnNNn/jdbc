package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ConnectionPool {
    private static final int DEFAULT_POOL_SIZE = 3;
    private final BlockingQueue<Connection> connectionPool;
    private final String url;
    private final String username;
    private final String password;

    public ConnectionPool(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.connectionPool = new LinkedBlockingQueue<>(DEFAULT_POOL_SIZE);
        initializePool();
    }

    private void initializePool() {
        try {
            Class.forName("org.h2.Driver");

            for (int i = 0; i < DEFAULT_POOL_SIZE; i++) {
                Connection connection = createNewConnection();
                connectionPool.offer(connection);
            }

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    private Connection createNewConnection() {
        try {
            Connection connection = DriverManager.getConnection(url, username, password);
            return connection;
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    public Connection getConnection() throws InterruptedException {
        Connection conn = connectionPool.take();
        try {
            if (conn.isClosed() || !conn.isValid(2)) {
                return createNewConnection();
            }
        } catch (SQLException e) {
            return createNewConnection();
        }
        return conn;
    }

    public void releaseConnection(Connection connection) {
        if (connection != null) {
            connectionPool.offer(connection);
        }
    }

    public void closeAllConnections() {
        for (Connection connection : connectionPool) {
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                System.err.println(e.getMessage());
            }
        }
        connectionPool.clear();
    }

    public static ConnectionPool getInstance(String url, String username, String password) {
        return new ConnectionPool(url, username, password);
    }
}