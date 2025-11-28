package com.taxibooking.service;

import java.util.Collection;
import java.util.Optional;

/**
 * Generic base interface for all service classes.
 * Defines common CRUD-like methods to ensure consistency and reusability.
 */
public interface BaseService<T> {

    /** Adds a new entity and returns its ID. */
    Optional<Long> add(T entity);

    /** Returns all entities of type T. */
    Collection<T> get();

    boolean remove(Long Id);
}
