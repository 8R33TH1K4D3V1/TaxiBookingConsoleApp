package com.taxibooking.model;

import com.taxibooking.service.BaseEntity;


/**
 * Represents a customer in the taxi booking system.
 */
public class Customer extends BaseEntity<Long> {

    private Long id;
    private String name;

    /** Default constructor */
    public Customer() {}

    /** Getters */
    public Long getId() {return id;}

    public String getName() {
        return name;
    }

    /** Setters */
    public void setId(final Long id) {this.id = id;}

    public void setName(final String name) {
        this.name = name;
    }
}
