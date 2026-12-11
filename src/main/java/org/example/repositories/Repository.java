package org.example.repositories;

import java.util.List;
import java.util.Optional;

public interface Repository<T, ID> {
    Optional<T> findByID(ID id);
    List<T> findAll();
    T save(T entity);
    void delete(T entity);
}
