package com.taxibooking.model;

import com.taxibooking.service.BaseEntityInterface;

public interface TaxiInterface extends BaseEntityInterface<Long> {

    int getSeater();
    boolean isAcAvailable();
    boolean isAvailable();
    DriverInterface getDriver();

    void setSeater(int seater);
    void setAcAvailable(boolean acAvailable);
    void setAvailable(boolean available);
    void setDriver(DriverInterface driver);
}
