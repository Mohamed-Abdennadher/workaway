package services;

import java.util.List;

public interface Crud<T> {
    void create(T obj) throws Exception;

    void update(T obj) throws Exception;

    void delete(int id) throws Exception;


    List<T> getAll() throws Exception;

}
