package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Main {
    public static void main(String[] args) throws SQLException, InterruptedException {
        String url = "jdbc:h2:mem:taskdb;DB_CLOSE_DELAY=-1";
        String username = "sa";
        String password = "";


        ConnectionPool connectionPool = ConnectionPool.getInstance(url, username, password);

        DatabaseInitializer dbInitializer = new DatabaseInitializer(connectionPool);
        dbInitializer.initializeDatabase();

        TaskDao taskDao = new TaskDaoImpl(connectionPool);
        TaskService taskService = new TaskService(taskDao);

        taskService.showMenu();

        connectionPool.closeAllConnections();

    }
}