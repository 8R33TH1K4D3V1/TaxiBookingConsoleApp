package com.taxibooking.service;

import com.taxibooking.db.DBConnection;
import com.taxibooking.model.Driver;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;

public class DriverServiceImpl implements DriverService {

    private DriverServiceImpl() {}

    private static final class Instance {
        private static final DriverServiceImpl SERVICE = new DriverServiceImpl();
    }

    public static DriverServiceImpl getInstance() {
        return Instance.SERVICE;
    }

    /** Add a new driver */
    @Override
    public Optional<Long> add(final Driver driver) {

        if (Objects.isNull(driver)) {
            return Optional.empty();
        }

        final String sql = """
        INSERT INTO driver (name, phone_no, rating)
        VALUES (?, ?, ?)
        RETURNING id
        """;

        try (final Connection conn = DBConnection.getConnection();
             final PreparedStatement psInsertDriver = conn.prepareStatement(sql)) {

            psInsertDriver.setString(1, driver.getName());
            psInsertDriver.setString(2, driver.getPhoneNo());
            psInsertDriver.setDouble(3, driver.getRating());

            try (final ResultSet rs = psInsertDriver.executeQuery()) {

                if (rs.next()) {
                    long generatedId = rs.getLong(1);
                    driver.setId(generatedId);
                    return Optional.of(generatedId);   // success return
                }
            }

        } catch (final SQLException e) {
            e.printStackTrace();
        }

        return Optional.empty();   // final safe default
    }

    /** Update driver info */
    @Override
    public void update(final Driver driver) {

        if (Objects.isNull(driver)){
            return;
        }

        final String sql = "UPDATE driver SET name = ?, phone_no = ?, rating = ? WHERE id = ?";

        try (final Connection conn = DBConnection.getConnection();
             final PreparedStatement psUpdateDriver = conn.prepareStatement(sql)) {

            psUpdateDriver.setString(1, driver.getName());
            psUpdateDriver.setString(2, driver.getPhoneNo());
            psUpdateDriver.setDouble(3, driver.getRating());
            psUpdateDriver.setLong(4, driver.getId());

            final long affected = psUpdateDriver.executeUpdate();
            if (affected == 0) {
                System.out.printf("Driver with ID %d not found.%n", driver.getId());
            }

        } catch (final SQLException e) {
            e.printStackTrace();
        }
    }

    /** Get a driver by ID */
    @Override
    public Optional<Driver> get(final Long id) {
        final String sql = "SELECT * FROM driver WHERE id = ?";

        try (final Connection conn = DBConnection.getConnection();
             final PreparedStatement psGetDriver = conn.prepareStatement(sql)) {

            psGetDriver.setLong(1, id);

            try (final ResultSet rsDriver = psGetDriver.executeQuery()) {

                if (rsDriver.next()) {
                    final Driver driver = new Driver();

                    driver.setId(rsDriver.getLong("id"));
                    driver.setName(rsDriver.getString("name"));
                    driver.setPhoneNo(rsDriver.getString("phone_no"));
                    driver.setRating(rsDriver.getDouble("rating"));
                    return Optional.of(driver);
                }
            }

        } catch (final SQLException e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }

    /** Get all drivers */
    @Override
    public Collection<Driver> get() {
        final String sql = "SELECT * FROM driver";
        final Collection<Driver> drivers = new ArrayList<>();

        try (final Connection conn = DBConnection.getConnection();
             final PreparedStatement psGetAllDrivers = conn.prepareStatement(sql);
             final ResultSet rsDrivers = psGetAllDrivers.executeQuery()) {

            while (rsDrivers.next()) {
                final Driver driver = new Driver();

                driver.setId(rsDrivers.getLong("id"));
                driver.setName(rsDrivers.getString("name"));
                driver.setPhoneNo(rsDrivers.getString("phone_no"));
                driver.setRating(rsDrivers.getDouble("rating"));
                drivers.add(driver);
            }

        } catch (final SQLException e) {
            e.printStackTrace();
        }

        return drivers;
    }

    /** Remove a driver by ID */
    @Override
    public boolean remove(final Long id) {
        final String sql = "DELETE FROM driver WHERE id = ?";

        try (final Connection conn = DBConnection.getConnection();
             final PreparedStatement psDeleteDriver = conn.prepareStatement(sql)) {

            psDeleteDriver.setLong(1, id);
            final int  affected = psDeleteDriver.executeUpdate();

            if (affected == 0) {
                System.out.printf("Driver with ID %d not found.%n", id);
            }
            return affected > 0;

        } catch (final SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
