package com.taxibooking.controller;

import com.taxibooking.model.Taxi;
import com.taxibooking.service.TaxiService;
import java.util.Collection;
import java.util.Optional;

/** Handles taxi-related operations (Singleton). */
public class TaxiController {

    private final TaxiService taxiService;

    /** Private constructor */
    private TaxiController() {
        this.taxiService = TaxiService.getInstance();
    }

    /** Singleton instance holder */
    private static final class Instance {
        private static final TaxiController CONTROLLER = new TaxiController();
    }

    /** Returns the singleton instance */
    public static TaxiController getInstance() {
        return Instance.CONTROLLER;
    }

    /** Returns all taxis */
    public Collection<Taxi> get() {
        return taxiService.get();
    }

    /** Returns taxi by ID */
    public Optional<Taxi> get(final Long id) {
        return taxiService.get(id);
    }

    /** Registers a taxi */
    public Optional  <Long> add(final Taxi taxi) {
        return taxiService.add(taxi);
    }

    /** Removes a taxi by ID */
    public boolean remove(final Long id) {
        return taxiService.remove(id);
    }

}
