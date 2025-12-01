package org.example;// DatabaseInitializer.java
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {
    private final ConnectionPool connectionPool;

    public DatabaseInitializer(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    public void initializeDatabase() throws InterruptedException {
        Connection connection = null;
        try {
            connection = connectionPool.getConnection();

            String createTableSQL = """
                    CREATE TABLE IF NOT EXISTS tasks (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        title VARCHAR(255) NOT NULL,
                        description TEXT,
                        completed BOOLEAN DEFAULT FALSE,
                        due_date DATE,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        priority VARCHAR(10) DEFAULT 'MEDIUM',
                        category VARCHAR(100)
                    )
                    """;

            try (Statement statement = connection.createStatement()) {
                statement.execute(createTableSQL);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

}