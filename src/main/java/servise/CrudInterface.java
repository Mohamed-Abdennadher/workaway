package servise;

import java.util.List;
import java.util.Set;

public interface CrudInterface<T> {
    public boolean insert(T object);
    public boolean update(T object);
    public boolean delete(T object);
    public T findById(String id);
    public List<T> findAll();
}
