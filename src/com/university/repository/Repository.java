package com.university.repository;

import com.university.model.Identifiable;

import java.util.List;
import java.util.Optional;

/** Generic storage abstraction. Services depend on this, not on how data is stored. */
public interface Repository<T extends Identifiable> {
    /** Insert or update (upsert) the entity and persist the change. */
    void save(T entity);
    Optional<T> findById(String id);
    List<T> findAll();
    boolean existsById(String id);
    /** @return true if something was removed */
    boolean deleteById(String id);
    int count();
}
