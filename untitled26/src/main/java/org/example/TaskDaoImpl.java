package org.example;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TaskDaoImpl implements TaskDao {
    private final ConnectionPool connectionPool;

    public TaskDaoImpl(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    @Override
    public Optional<Task> findById(Long id) {
        String sql = "SELECT * FROM tasks WHERE id = ?";
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setLong(1, id);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    return Optional.of(mapResultSetToTask(rs));
                }
            }
        } catch (SQLException | InterruptedException e) {
            throw new RuntimeException("Error finding task by id: " + id, e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
        return Optional.empty();
    }



    @Override
    public List<Task> findAll() {
        List<Task> tasks = new ArrayList<>();

        String sql = "SELECT * FROM tasks ORDER BY due_date";

        Connection connection = null;
        try {
            connection = connectionPool.getConnection();

            try (PreparedStatement stmt = connection.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    tasks.add(mapResultSetToTask(rs));
                }
            }

            return tasks;

        } catch (SQLException | InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public Long save(Task task) {
        String sql = "INSERT INTO tasks (title, description, completed, due_date, created_at, priority, category) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();


            connection.setAutoCommit(false);

            try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, task.getTitle());
                stmt.setString(2, task.getDescription());
                stmt.setBoolean(3, task.isCompleted());
                stmt.setDate(4, Date.valueOf(task.getDueDate()));
                stmt.setTimestamp(5, Timestamp.valueOf(task.getCreatedAt()));
                stmt.setString(6, task.getPriority().name());
                stmt.setString(7, task.getCategory());

                int affectedRows = stmt.executeUpdate();



                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        Long generatedId = generatedKeys.getLong(1);
                        connection.commit();
                        return generatedId;
                    } else {
                        throw new SQLException("ошибка");
                    }
                }
            }
        } catch (SQLException | InterruptedException e) {
            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException ex) {
                }
            }
            throw new RuntimeException(e);
        } finally {
            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException e) {
                    System.err.println(e.getMessage());
                }
                connectionPool.releaseConnection(connection);
            }
        }
    }
    @Override
    public boolean update(Task task) {
        String sql = "UPDATE tasks SET title = ?, description = ?, completed = ?, " +
                "due_date = ?, priority = ?, category = ? WHERE id = ?";
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();
            connection.setAutoCommit(false);

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, task.getTitle());
                stmt.setString(2, task.getDescription());
                stmt.setBoolean(3, task.isCompleted());
                stmt.setDate(4, Date.valueOf(task.getDueDate()));
                stmt.setString(5, task.getPriority().name());
                stmt.setString(6, task.getCategory());
                stmt.setLong(7, task.getId());

                int affectedRows = stmt.executeUpdate();
                connection.commit();
                return affectedRows > 0;
            }
        } catch (SQLException | InterruptedException e) {
            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException ex) {
                    System.err.println(ex.getMessage());
                }
            }
            throw new RuntimeException(e);
        } finally {
            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException e) {
                    System.err.println(e.getMessage());
                }
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM tasks WHERE id = ?";
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();
            connection.setAutoCommit(false);

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setLong(1, id);
                int affectedRows = stmt.executeUpdate();
                connection.commit();
                return affectedRows > 0;
            }
        } catch (SQLException | InterruptedException e) {
            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException ex) {
                    System.err.println(ex.getMessage());
                }
            }
            throw new RuntimeException(e);
        } finally {
            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException e) {
                    System.err.println(e.getMessage());
                }
                connectionPool.releaseConnection(connection);
            }
        }
    }

    @Override
    public List<Task> findByCompleted(boolean completed) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE completed = ? ORDER BY due_date";
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setBoolean(1, completed);
                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    tasks.add(mapResultSetToTask(rs));
                }
            }
        } catch (SQLException | InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
        return tasks;
    }

    @Override
    public List<Task> findTodayTasks() {
        return findByDueDate(LocalDate.now());
    }

    @Override
    public List<Task> findByDueDate(LocalDate dueDate) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE due_date = ? ORDER BY " +
                "CASE priority WHEN 'HIGH' THEN 1 WHEN 'MEDIUM' THEN 2 ELSE 3 END";
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setDate(1, Date.valueOf(dueDate));
                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    tasks.add(mapResultSetToTask(rs));
                }
            }
        } catch (SQLException | InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
        return tasks;
    }


    @Override
    public List<Task> findOverdueTasks() {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE due_date < ? AND completed = false ORDER BY due_date";
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setDate(1, Date.valueOf(LocalDate.now()));
                ResultSet rs = stmt.executeQuery();

                while (rs.next()) {
                    tasks.add(mapResultSetToTask(rs));
                }
            }
        } catch (SQLException | InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            if (connection != null) {
                connectionPool.releaseConnection(connection);
            }
        }
        return tasks;
    }



    @Override
    public boolean markAsCompleted(Long id) {
        String sql = "UPDATE tasks SET completed = true WHERE id = ?";
        Connection connection = null;

        try {
            connection = connectionPool.getConnection();
            connection.setAutoCommit(false);

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setLong(1, id);
                int affectedRows = stmt.executeUpdate();
                connection.commit();
                return affectedRows > 0;
            }
        } catch (SQLException | InterruptedException e) {
            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException ex) {
                    System.err.println(ex.getMessage());
                }
            }
            throw new RuntimeException(e);
        } finally {
            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException e) {
                    System.err.println(e.getMessage());
                }
                connectionPool.releaseConnection(connection);
            }
        }
    }




    private Task mapResultSetToTask(ResultSet rs) throws SQLException {
        Task task = new Task();
        task.setId(rs.getLong("id"));
        task.setTitle(rs.getString("title"));
        task.setDescription(rs.getString("description"));
        task.setCompleted(rs.getBoolean("completed"));
        task.setDueDate(rs.getDate("due_date").toLocalDate());
        task.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        task.setPriority(Task.Priority.valueOf(rs.getString("priority")));
        task.setCategory(rs.getString("category"));
        return task;
    }
}