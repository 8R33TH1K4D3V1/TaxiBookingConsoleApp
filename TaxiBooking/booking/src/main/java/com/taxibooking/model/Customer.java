package com.taxibooking.model;

/**
 * Represents a customer in the taxi booking system.
 */
public class Customer {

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
