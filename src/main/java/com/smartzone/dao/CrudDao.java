package com.smartzone.dao;

import java.util.List;
import java.util.Optional;

/** Generic CRUD contract. Services depend on these interfaces, not on JDBC. */
public interface CrudDao<T, ID> {
    /** Inserts the entity if it has no id yet, otherwise updates it. */
    T save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    boolean deleteById(ID id);
}
