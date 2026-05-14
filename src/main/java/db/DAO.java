package db;

import java.sql.SQLException;
import java.util.List;

public interface DAO<T> {
    
    List<T> findAll() throws SQLException;

    T findById(int id) throws SQLException;

    int create(T t) throws SQLException;

    boolean update(T t) throws SQLException;

    boolean delete(int id) throws SQLException;

}
