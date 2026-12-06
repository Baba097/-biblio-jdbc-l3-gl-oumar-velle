package sn.isi.biblio.dao;

import java.util.List;
import java.util.Optional;

public interface GenericDao<T, ID>{
    T save(T entity);
    Optional<T> findById(ID id);
    boolean update(T entity);
    boolean delete(ID id);
    List<T> findAll();
}
