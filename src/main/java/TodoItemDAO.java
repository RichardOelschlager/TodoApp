import java.util.List;

public interface TodoItemDAO {
    TodoItem create(TodoItem todoItem);
    TodoItem findById(int id);
    List<TodoItem> findAll();
    List<TodoItem> findByDoneStatus(boolean done);
    List<TodoItem> findByAssigneeId(int personId);
    boolean deleteById(int id);
}
