package com.taxibooking.service;

import com.taxibooking.model.Driver;

import java.util.Optional;

/**
 * Service interface for driver-related operations.
 */
public interface DriverService extends BaseService<Driver>{

    /** Update driver info */
    void update(final Driver driver);

    /** Get driver by ID */
    Optional<Driver> get(final Long id);

    boolean remove (final Long id);

    static DriverService getInstance() {
        return DriverServiceImpl.getInstance();
    }
}