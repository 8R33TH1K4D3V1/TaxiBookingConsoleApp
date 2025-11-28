package com.taxibooking.service;

import com.taxibooking.db.DBConnection;
import com.taxibooking.model.Driver;
import com.taxibooking.model.DriverInterface;
import com.taxibooking.model.Taxi;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;

/**
 * TaxiService backed by PostgreSQL database.
 * Handles CRUD operations for taxis and their drivers.
 */
public class TaxiServiceImpl implements TaxiService {

    private TaxiServiceImpl() {}

    private static final class Instance {
        private static final TaxiServiceImpl SERVICE = new TaxiServiceImpl();
    }

    public static TaxiServiceImpl getInstance() {
        return Instance.SERVICE;
    }

    /** Get all taxis with drivers */
    @Override
    public Collection<Taxi> get() {
        final String sql = "SELECT t.id AS taxi_id, t.seater, t.is_ac_available, t.is_available, " +
                "d.id AS driver_id, d.name AS driver_name, d.phone_no, d.rating " +
                "FROM taxi t JOIN driver d ON t.driver_id = d.id";

        final Collection<Taxi> taxis = new ArrayList<>();

        try (final Connection conn = DBConnection.getConnection();
             final PreparedStatement psGetTaxis = conn.prepareStatement(sql);
             final ResultSet rsTaxis = psGetTaxis.executeQuery()) {

            while (rsTaxis.next()) {
                taxis.add(mapResultSetToTaxi(rsTaxis));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return taxis;
    }

    /** Get a taxi by ID */
    @Override
    public Optional <Taxi>  get(final Long id) {
        final String sql = """
                SELECT t.id AS taxi_id, t.seater, t.is_ac_available, t.is_available,
                       d.id AS driver_id, d.name AS driver_name, d.phone_no, d.rating
                FROM taxi t
                JOIN driver d ON t.driver_id = d.id
                WHERE t.id = ?
                """;

        try (final Connection conn = DBConnection.getConnection();
             final PreparedStatement psGetTaxi = conn.prepareStatement(sql)) {

            psGetTaxi.setLong(1, id);

            try (final ResultSet rsTaxi = psGetTaxi.executeQuery()) {

                if (rsTaxi.next()) {
                    return Optional.of(mapResultSetToTaxi(rsTaxi));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public Optional<Long> add(final Taxi taxi) {

        if (Objects.isNull(taxi) || Objects.isNull(taxi.getDriver())) {
            return Optional.empty();
        }

        final DriverInterface driver = taxi.getDriver();
        final String findDriverSql = "SELECT id FROM driver WHERE phone_no = ?";
        final String insertDriverSql = "INSERT INTO driver (name, phone_no, rating) VALUES (?, ?, ?) RETURNING id";
        final String findTaxiSql = "SELECT id FROM taxi WHERE driver_id = ? AND seater = ? AND is_ac_available = ?";
        final String insertTaxiSql = "INSERT INTO taxi (driver_id, seater, is_ac_available, is_available) VALUES (?, ?, ?, ?) RETURNING id";

        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Check if driver already exists
            try (PreparedStatement psFindDriver = conn.prepareStatement(findDriverSql)) {
                psFindDriver.setString(1, driver.getPhoneNo());

                try (ResultSet rs = psFindDriver.executeQuery()) {
                    if (rs.next()) {
                        driver.setId(rs.getLong("id"));
                    } else {
                        try (PreparedStatement psInsertDriver = conn.prepareStatement(insertDriverSql)) {
                            psInsertDriver.setString(1, driver.getName());
                            psInsertDriver.setString(2, driver.getPhoneNo());
                            psInsertDriver.setDouble(3, driver.getRating());

                            try (ResultSet rsDriver = psInsertDriver.executeQuery()) {
                                if (rsDriver.next()) {
                                    driver.setId(rsDriver.getLong(1));
                                } else {
                                    throw new SQLException("Failed to create Driver record");
                                }
                            }
                        }
                    }
                }
            }

            // Check if taxi already exists
            try (PreparedStatement psFindTaxi = conn.prepareStatement(findTaxiSql)) {
                psFindTaxi.setLong(1, driver.getId());
                psFindTaxi.setInt(2, taxi.getSeater());
                psFindTaxi.setBoolean(3, taxi.isAcAvailable());

                try (ResultSet rs = psFindTaxi.executeQuery()) {
                    if (rs.next()) {
                        taxi.setId(rs.getLong("id")); // just reuse existing taxi ID
                    } else {
                        try (PreparedStatement psInsertTaxi = conn.prepareStatement(insertTaxiSql)) {
                            psInsertTaxi.setLong(1, driver.getId());
                            psInsertTaxi.setInt(2, taxi.getSeater());
                            psInsertTaxi.setBoolean(3, taxi.isAcAvailable());
                            psInsertTaxi.setBoolean(4, taxi.isAvailable());

                            try (ResultSet rsTaxi = psInsertTaxi.executeQuery()) {
                                if (rsTaxi.next()) {
                                    taxi.setId(rsTaxi.getLong(1));
                                }
                            }
                        }
                    }
                }
            }

            conn.commit();
            return Optional.of(taxi.getId());

        } catch (SQLException e) {
            e.printStackTrace();
            if (Objects.nonNull(conn)) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } finally {
            if (Objects.nonNull(conn)) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }

        return Optional.empty();
    }

    /** Remove a taxi (bookings auto-deleted by DB cascade) */
    @Override
    public boolean remove(final Long id) {
        final String deleteTaxiSql = "DELETE FROM taxi WHERE id = ?";

        try (final Connection conn = DBConnection.getConnection();
             final PreparedStatement psDeleteTaxi = conn.prepareStatement(deleteTaxiSql)) {

            psDeleteTaxi.setLong(1, id);
            return psDeleteTaxi.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Map ResultSet to Taxi object */
    private Taxi mapResultSetToTaxi(final ResultSet rs) throws SQLException {
        final Taxi taxi = new Taxi();

        taxi.setId(rs.getLong("taxi_id"));
        taxi.setSeater(rs.getInt("seater"));
        taxi.setAcAvailable(rs.getBoolean("is_ac_available"));
        taxi.setAvailable(rs.getBoolean("is_available"));
        final Driver driver = new Driver();

        driver.setId(rs.getLong("driver_id"));
        driver.setName(rs.getString("driver_name"));
        driver.setPhoneNo(rs.getString("phone_no"));
        driver.setRating(rs.getDouble("rating"));
        taxi.setDriver(driver);
        return taxi;
    }
}
