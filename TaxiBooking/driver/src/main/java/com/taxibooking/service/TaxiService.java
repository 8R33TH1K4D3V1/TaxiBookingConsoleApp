package com.taxibooking.service;

import com.taxibooking.model.Taxi;

import java.util.Optional;

/** Service interface for Taxi operations. */
public interface TaxiService extends BaseService<Taxi> {

    /** Get a single taxi by ID. */
    Optional<Taxi> get(final Long id);

    /**Get a single taxi by ID. */
    boolean remove(final Long id);

    /** Singleton access */
    static TaxiService getInstance() {
        return TaxiServiceImpl.getInstance();
    }
}
