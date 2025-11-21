package com.taxibooking.model;

/** Taxi entity with driver, seater count, AC, and availability */
public class Taxi implements ITaxi {

    private Long id;
    private int seater;
    private boolean acAvailable;
    private boolean available;
    private IDriver driver;

    public Taxi() {}

    /** Getters */

    public Long getId(){return id;}

    public int getSeater() { return seater; }

    public boolean isAcAvailable() { return acAvailable; }

    public boolean isAvailable() { return available; }

    public IDriver getDriver() { return driver; }

    /**Setters*/

    public void setId(final Long id ){this.id= id;}

    public void setSeater(final int seater) { this.seater = seater; }

    public void setAcAvailable(final boolean acAvailable) { this.acAvailable = acAvailable; }

    public void setAvailable(final boolean available) { this.available = available; }

    public void setDriver(final IDriver driver) { this.driver = driver; }
}
