package com.taxibooking.service;

import com.taxibooking.db.DBConnection;
import com.taxibooking.model.Booking;
import com.taxibooking.model.Customer;
import com.taxibooking.model.IDriver;
import com.taxibooking.model.ITaxi;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;

class BookingServiceImpl implements BookingService {

    private final FareService fareService;
    private final TaxiService taxiService;
    private final DriverService driverService;

    private BookingServiceImpl() {
        this.fareService = FareService.getInstance();
        this.taxiService = TaxiService.getInstance();
        this.driverService = DriverService.getInstance();
    }

    private static final class Instance {
        private static final BookingServiceImpl SERVICE = new BookingServiceImpl();
    }


    static BookingService getService() {
        return Instance.SERVICE;
    }

    /**
     * Add a booking
     */
    @Override
    public Long add(final Booking booking) {

        if (Objects.isNull(booking)
                || Objects.isNull(booking.getTaxi())
                || Objects.isNull(booking.getCustomer())) {
            return null;
        }

        final ITaxi taxi = booking.getTaxi();
        final Customer customer = booking.getCustomer();

        if (!taxi.isAvailable()) {
            return null;
        }

        final double fare = fareService.get(booking.getDistance(), taxi.isAcAvailable(), taxi.getSeater());

        booking.setFare(fare);
        booking.setActive(true);

        try (final Connection conn = DBConnection.getConnection()) {
            final String checkCustomerSql = "SELECT id FROM customer WHERE id = ?";

            try (final PreparedStatement psCheckCustomer = conn.prepareStatement(checkCustomerSql)) {
                psCheckCustomer.setLong(1, customer.getId());

                try (final ResultSet rsCheckCustomer = psCheckCustomer.executeQuery()) {

                    if (!rsCheckCustomer.next()) {
                        final String insertCustomerSql = "INSERT INTO customer (id, name) VALUES (?, ?)";

                        try (final PreparedStatement psInsertCustomer = conn.prepareStatement(insertCustomerSql)) {
                            psInsertCustomer.setLong(1, customer.getId());
                            psInsertCustomer.setString(2, customer.getName());
                            psInsertCustomer.executeUpdate();
                        }
                    }
                }
            }

            final String insertBookingSql = "INSERT INTO booking (customer_id, taxi_id, pickup_location, drop_location, fare, distance, is_active) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id";

            try (final PreparedStatement psInsertBooking = conn.prepareStatement(insertBookingSql)) {
                psInsertBooking.setLong(1, customer.getId());
                psInsertBooking.setLong(2, taxi.getId());
                psInsertBooking.setString(3, booking.getPickupLocation());
                psInsertBooking.setString(4, booking.getDropLocation());
                psInsertBooking.setDouble(5, fare);
                psInsertBooking.setDouble(6, booking.getDistance());
                psInsertBooking.setBoolean(7, true);

                try (final ResultSet rsInsertBooking = psInsertBooking.executeQuery()) {

                    if (rsInsertBooking.next()) {

                        final Long bookingId = rsInsertBooking.getLong("id");
                        booking.setId(bookingId);

                        final String updateTaxiSql = "UPDATE taxi SET is_available = false WHERE id = ?";

                        try (final PreparedStatement psUpdateTaxi = conn.prepareStatement(updateTaxiSql)) {
                            psUpdateTaxi.setLong(1, taxi.getId());
                            psUpdateTaxi.executeUpdate();
                        }

                        return bookingId;
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }

        return null;
    }

    /**
     * Get all bookings with taxi details only
     */
    @Override
    public Collection<Booking> get() {
        final Collection<Booking> bookings = new ArrayList<>();
        final String sql = "SELECT * FROM booking";

        try (final Connection conn = DBConnection.getConnection();
             final PreparedStatement psGetBookings = conn.prepareStatement(sql);
             final ResultSet rsBookings = psGetBookings.executeQuery()) {

            while (rsBookings.next()) {
                final Booking booking = mapResultSetToBooking(rsBookings);


                final Long taxiId = rsBookings.getLong("taxi_id");
                if (taxiId > 0) {

                    final ITaxi taxi = taxiService.get(taxiId);

                    if (Objects.nonNull(taxi)) {
                        final IDriver driver = taxi.getDriver();

                        if (Objects.nonNull(driver)) {
                            taxi.setDriver(driverService.get(driver.getId()));
                        }

                        booking.setTaxi(taxi);
                    }
                }

                bookings.add(booking);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bookings;
    }


    /**
     * End a booking and mark taxi available
     */
    @Override
    public void end(final Long bookingId) {
        final String getTaxiSql = "SELECT taxi_id FROM booking WHERE id = ?";
        final String updateBookingSql = "UPDATE booking SET is_active = false WHERE id = ?";
        final String updateTaxiSql = "UPDATE taxi SET is_available = true WHERE id = ?";

        try (final Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            Long taxiId = null;

            try (final PreparedStatement psGetTaxi = conn.prepareStatement(getTaxiSql)) {
                psGetTaxi.setLong(1, bookingId);

                try (final ResultSet rsGetTaxi = psGetTaxi.executeQuery()) {

                    if (rsGetTaxi.next()) taxiId = rsGetTaxi.getLong("taxi_id");
                }
            }

            try (final PreparedStatement psUpdateBooking = conn.prepareStatement(updateBookingSql)) {
                psUpdateBooking.setLong(1, bookingId);
                psUpdateBooking.executeUpdate();
            }

            if (Objects.nonNull(taxiId)) {

                try (final PreparedStatement psUpdateTaxi = conn.prepareStatement(updateTaxiSql)) {
                    psUpdateTaxi.setLong(1, taxiId);
                    psUpdateTaxi.executeUpdate();
                }
            }

            conn.commit();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Map ResultSet to Booking object
     */
    private Booking mapResultSetToBooking(final ResultSet rs) throws SQLException {
        final Booking booking = new Booking();

        booking.setId(rs.getLong("id"));
        booking.setActive(rs.getBoolean("is_active"));
        booking.setFare(rs.getDouble("fare"));
        booking.setPickupLocation(rs.getString("pickup_location"));
        booking.setDropLocation(rs.getString("drop_location"));
        booking.setDistance(rs.getDouble("distance"));
        return booking;
    }

    @Override
    public Collection<Booking> get(final Long customerId) {
        final Collection<Booking> bookings = new ArrayList<>();
        final String sql = "SELECT * FROM booking WHERE customer_id = ?";

        try (final Connection conn = DBConnection.getConnection();
             final PreparedStatement psGetCustomerBookings = conn.prepareStatement(sql)) {

            psGetCustomerBookings.setLong(1, customerId);

            try (final ResultSet rsCustomerBookings = psGetCustomerBookings.executeQuery()) {

                while (rsCustomerBookings.next()) {
                    final Booking booking = mapResultSetToBooking(rsCustomerBookings);

                    final Long taxiId = rsCustomerBookings.getLong("taxi_id");
                    if (taxiId > 0) {

                        final ITaxi taxi = taxiService.get(taxiId);

                        if (Objects.nonNull(taxi) && Objects.nonNull(taxi.getDriver())) {
                            taxi.setDriver(driverService.get(taxi.getDriver().getId()));
                        }
                        booking.setTaxi(taxi);
                    }

                    Customer customer = new Customer();
                    customer.setId(customerId);
                    booking.setCustomer(customer);

                    bookings.add(booking);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return bookings;
    }

    @Override
    public void rate(final Long customerId, final Long taxiId, final double rating) {

        final ITaxi taxi = taxiService.get(taxiId);

        if (Objects.isNull(taxi) || Objects.isNull(taxi.getDriver())) {
            return;
        }

        final Collection<Booking> bookings = get(customerId);

        boolean hasCompletedBooking = false;
        for (final Booking booking : bookings) {
            final ITaxi bookingTaxi = booking.getTaxi();

            if (!booking.isActive()
                    && Objects.nonNull(bookingTaxi)
                    && bookingTaxi.getId().equals(taxiId)) {

                hasCompletedBooking = true;
                break;
            }
        }

        if (!hasCompletedBooking) {
            return;
        }

        final Long driverId = taxi.getDriver().getId();
        final String sql = "UPDATE driver SET rating = ? WHERE id = ?";

        try (final Connection conn = DBConnection.getConnection();
             final PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, rating);
            ps.setLong(2, driverId);
            ps.executeUpdate();
            taxi.getDriver().setRating(rating);

        } catch (final SQLException e) {
            e.printStackTrace();
        }
    }
}