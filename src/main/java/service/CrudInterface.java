package service;

import java.util.List;

public interface CrudInterface<T> {
    public boolean insert(T object);
    public boolean update(T object);
    public boolean delete(T object);
    public T findById(String id);
    public List<T> findAll();
}
