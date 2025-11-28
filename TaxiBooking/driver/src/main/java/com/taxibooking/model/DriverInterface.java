package com.taxibooking.model;

import com.taxibooking.service.BaseEntityInterface;

public interface DriverInterface extends BaseEntityInterface<Long> {

    String getPhoneNo();
    double getRating();
    String getName();

    void setName(String name);
    void setRating(double rate);
    void setPhoneNo(String phoneNo);
}
