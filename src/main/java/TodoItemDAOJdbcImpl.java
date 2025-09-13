import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TodoItemDAOJdbcImpl implements TodoItemDAO {
    private final Connection connection;

    public TodoItemDAOJdbcImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public TodoItem create(TodoItem todoItem) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO todo_item (title, description, deadline, done, assignee_id) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, todoItem.getTitle());
            ps.setString(2, todoItem.getDescription());
            ps.setDate(3, Date.valueOf(todoItem.getDeadline()));
            ps.setBoolean(4, todoItem.isDone());

            if (todoItem.getAssignee() != null) {
                ps.setInt(5, todoItem.getAssignee().getId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                todoItem.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return todoItem;
    }

    @Override
    public TodoItem findById(int id) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "SELECT " +
                            "t.todo_id AS t_id, t.title, t.description, t.deadline, t.done, " +
                            "p.person_id AS p_id, p.first_name AS p_first_name, p.last_name AS p_last_name " +
                            "FROM todo_item t " +
                            "LEFT JOIN person p ON t.assignee_id = p.person_id " +
                            "WHERE t.todo_id = ?"
            );
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Person assignee = null;
                if (rs.getObject("p_id") != null) {
                    assignee = new Person(
                            rs.getInt("p_id"),
                            rs.getString("p_first_name"),
                            rs.getString("p_last_name")
                    );
                }

                return new TodoItem(
                        rs.getInt("t_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getDate("deadline").toLocalDate(),
                        rs.getBoolean("done"),
                        assignee
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }



    @Override
    public List<TodoItem> findAll() {
        List<TodoItem> items = new ArrayList<>();
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT " +
                            "t.todo_id AS t_id, t.title, t.description, t.deadline, t.done, " +
                            "p.person_id AS p_id, p.first_name AS p_first_name, p.last_name AS p_last_name " +
                            "FROM todo_item t " +
                            "LEFT JOIN person p ON t.assignee_id = p.person_id"
            );

            while (rs.next()) {
                Person assignee = null;
                if (rs.getObject("p_id") != null) {
                    assignee = new Person(
                            rs.getInt("p_id"),
                            rs.getString("p_first_name"),
                            rs.getString("p_last_name")
                    );
                }

                items.add(new TodoItem(
                        rs.getInt("t_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getDate("deadline").toLocalDate(),
                        rs.getBoolean("done"),
                        assignee
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }



    @Override
    public List<TodoItem> findByDoneStatus(boolean done) {
        List<TodoItem> items = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "SELECT t.*, p.id AS p_id, p.first_name, p.last_name " +
                            "FROM todo_item t LEFT JOIN person p ON t.assignee_id = p.id WHERE t.done = ?"
            );
            ps.setBoolean(1, done);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Person assignee = null;
                if (rs.getInt("p_id") != 0) {
                    assignee = new Person(
                            rs.getInt("p_id"),
                            rs.getString("first_name"),
                            rs.getString("last_name")
                    );
                }
                items.add(new TodoItem(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getDate("deadline").toLocalDate(),
                        rs.getBoolean("done"),
                        assignee
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }

    @Override
    public List<TodoItem> findByAssigneeId(int personId) {
        List<TodoItem> items = new ArrayList<>();
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "SELECT t.*, p.id AS p_id, p.first_name, p.last_name " +
                            "FROM todo_item t LEFT JOIN person p ON t.assignee_id = p.id WHERE p.id = ?"
            );
            ps.setInt(1, personId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Person assignee = null;
                if (rs.getInt("p_id") != 0) {
                    assignee = new Person(
                            rs.getInt("p_id"),
                            rs.getString("first_name"),
                            rs.getString("last_name")
                    );
                }
                items.add(new TodoItem(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getDate("deadline").toLocalDate(),
                        rs.getBoolean("done"),
                        assignee
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }

    @Override
    public boolean deleteById(int id) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM todo_item WHERE id = ?"
            );
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
