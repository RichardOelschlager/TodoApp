import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PersonDAO personDAO = new PersonDAOJdbcImpl(conn);
            TodoItemDAO todoDAO = new TodoItemDAOJdbcImpl(conn);

            // Example: create and fetch a person
            Person p = personDAO.create(new Person(0, "Richard", "Oelschlager"));
            System.out.println("Created: " + p);

            // Example: create a todo
            TodoItem item = new TodoItem(0, "Finish Assignment", "Refactor JDBC Todo",
                    java.time.LocalDate.now().plusDays(3),
                    false, p);
            todoDAO.create(item);
            System.out.println("Created: " + item);

            // Fetch all todos
            todoDAO.findAll().forEach(System.out::println);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
