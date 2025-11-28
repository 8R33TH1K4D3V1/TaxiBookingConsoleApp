package com.taxibooking.model;

import com.taxibooking.service.BaseEntity;


/** Taxi entity with driver, seater count, AC, and availability */
public class Taxi extends BaseEntity<Long> implements TaxiInterface {


    private int seater;
    private boolean acAvailable;
    private boolean available;
    private DriverInterface driver;

    public Taxi() {}

    /** Getters */

    public int getSeater() { return seater; }

    public boolean isAcAvailable() { return acAvailable; }

    public boolean isAvailable() { return available; }

    public DriverInterface getDriver() { return driver; }

    /**Setters*/

    public void setSeater(final int seater) { this.seater = seater; }

    public void setAcAvailable(final boolean acAvailable) { this.acAvailable = acAvailable; }

    public void setAvailable(final boolean available) { this.available = available; }

    public void setDriver(final DriverInterface driver) { this.driver = driver; }
}
