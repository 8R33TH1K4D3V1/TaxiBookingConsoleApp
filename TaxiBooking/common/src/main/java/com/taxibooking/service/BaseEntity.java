package com.taxibooking.service;


public abstract class BaseEntity<T> implements BaseEntityInterface<T> {
    private T id;

    @Override
    public T getId() {
        return id;
    }

    @Override
    public void setId(T id) {
        this.id = id;
    }
}

