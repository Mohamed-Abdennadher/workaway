package servise;

import java.util.List;

public interface CrudInterface<T> {
    public void insert(T object);
    public void update(T object);
    public void delete(T object);
    public T find(T object);
    public List<T> findAll();
}
