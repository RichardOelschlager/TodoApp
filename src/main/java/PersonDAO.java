import java.util.List;

public interface PersonDAO {
    Person create(Person person);
    Person findById(int id);
    List<Person> findAll();
    boolean deleteById(int id);
}
