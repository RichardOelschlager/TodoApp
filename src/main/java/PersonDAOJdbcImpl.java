import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonDAOJdbcImpl implements PersonDAO {
    private final Connection connection;

    public PersonDAOJdbcImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Person create(Person person) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO person (first_name, last_name) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, person.getFirstName());
            ps.setString(2, person.getLastName());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                person.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return person;
    }

    @Override
    public Person findById(int id) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM person WHERE id = ?"
            );
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Person(
                        rs.getInt("id"),
                        rs.getString("first_name"),
                        rs.getString("last_name")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Person> findAll() {
        List<Person> people = new ArrayList<>();
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM person");
            while (rs.next()) {
                people.add(new Person(
                        rs.getInt("id"),
                        rs.getString("first_name"),
                        rs.getString("last_name")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return people;
    }

    @Override
    public boolean deleteById(int id) {
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM person WHERE id = ?"
            );
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
