// common module
package com.taxibooking.model;

public interface ITaxi {
    Long getId();

    int getSeater();

    boolean isAcAvailable();

    boolean isAvailable();

    IDriver getDriver();

    void setId(final Long id);

    void setSeater(final int seater);

    void setAcAvailable(final boolean acAvailable);

    void setAvailable(final boolean available);

    void setDriver(final IDriver driver);
}
