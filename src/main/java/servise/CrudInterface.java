package servise;

import java.util.List;
import java.util.Set;

public interface CrudInterface<T> {
    public void insert(T object);
    public void update(T object);
    public void delete(T object);
    public T findById(String id);
    public List<T> findAll();
}
