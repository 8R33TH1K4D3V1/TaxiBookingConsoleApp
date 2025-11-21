package com.taxibooking.model;

public interface IDriver {

    Long getId();

    String getPhoneNo();

    double getRating();

    String getName();

    void setId(final Long id);

    void setName(final String name);

    void setRating(final double rate);


}
