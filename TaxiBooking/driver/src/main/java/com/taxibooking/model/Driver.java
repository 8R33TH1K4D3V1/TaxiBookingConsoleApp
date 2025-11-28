package com.taxibooking.model;

import com.taxibooking.service.BaseEntity;

public class Driver extends BaseEntity<Long> implements DriverInterface {

    private String phoneNo;
    private double rating;
    private String name;

    public Driver() {}

    @Override
    public String getName() { return name; }

    @Override
    public double getRating() { return rating; }

    @Override
    public String getPhoneNo() { return phoneNo; }

    @Override
    public void setName(String name) { this.name = name; }

    @Override
    public void setRating(double rating) { this.rating = rating; }

    @Override
    public void setPhoneNo(String phoneNo) { this.phoneNo = phoneNo; }
}
