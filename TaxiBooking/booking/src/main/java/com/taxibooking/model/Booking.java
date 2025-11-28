package com.taxibooking.model;

import com.taxibooking.service.BaseEntity;


/**
 * Represents a taxi booking in the system.
 * Contains booking details, distance, and active status.
 */
public class Booking extends BaseEntity<Long> {

    private TaxiInterface taxi;
    private Customer customer;
    private String pickupLocation;
    private String dropLocation;
    private double fare;
    private boolean isActive;
    private double distance;

    /** No-argument constructor */
    public Booking() {}

    /** Getters */

    public TaxiInterface getTaxi() {
        return taxi;
    }

    public Customer getCustomer() {
        return customer;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public String getDropLocation() {
        return dropLocation;
    }

    public double getFare() {
        return fare;
    }

    public boolean isActive() {
        return isActive;
    }

    public double getDistance() {
        return distance;
    }

    /** Setters */

    public void setTaxi(final TaxiInterface taxi) {
        this.taxi = taxi;
    }

    public void setCustomer(final Customer customer) {
        this.customer = customer;
    }

    public void setPickupLocation(final String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public void setDropLocation(final String dropLocation) {
        this.dropLocation = dropLocation;
    }

    public void setFare(final double fare) {
        this.fare = fare;
    }

    public void setActive(final boolean active) {
        this.isActive = active;
    }

    public void setDistance(final double distance) {
        this.distance = distance;
    }
}
