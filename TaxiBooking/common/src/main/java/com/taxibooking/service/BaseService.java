package com.taxibooking.service;

import java.util.Collection;

/**
 * Generic base interface for all service classes.
 * Defines common CRUD-like methods to ensure consistency and reusability.
 */
public interface BaseService<T> {

    /** Adds a new entity and returns its ID. */
    Long add(T entity);

    /** Returns all entities of type T. */
    Collection<T> get();
}
