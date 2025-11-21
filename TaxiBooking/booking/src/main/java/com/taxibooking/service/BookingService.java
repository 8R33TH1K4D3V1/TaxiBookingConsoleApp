package com.taxibooking.service;

import com.taxibooking.model.Booking;

import java.util.Collection;

/** Booking service with CRUD and specialized methods */
public interface BookingService extends BaseService<Booking> {

    /** End an active booking */
    void end(final Long bookingId);

    /** Rate a driver */
    void rate(final Long CustomerId,final Long taxiId,final double rating);

    /** Get all bookings for a specific customer */
    Collection<Booking> get(final Long CustomerId);

    /** Singleton access */
    static BookingService getInstance() {
        return BookingServiceImpl.getService();
    }
}
