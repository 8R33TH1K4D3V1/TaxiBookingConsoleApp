package com.taxibooking.view;

import com.taxibooking.controller.BookingController;
import com.taxibooking.controller.DriverController;
import com.taxibooking.model.*;


import java.util.Scanner;
import java.util.Objects;

public class DriverMenu {

    private final Scanner input = new Scanner(System.in);
    private final BookingController bookingController;
    private final DriverController driverController;

    public DriverMenu(final BookingController bookingController,
                      final DriverController driverController) {
        this.bookingController = bookingController;
        this.driverController = driverController;
    }

    public void displayMenu() {
        final Driver currentDriver = login();

        if (Objects.isNull(currentDriver)) {
            return;
        }

        int choice;
        do {
            menu();
            choice = readInt("Enter choice: ");

            switch (choice) {
                case 1 -> viewCurrentBookings(currentDriver);
                case 2 -> editProfile(currentDriver);
                case 3 -> viewBookingHistory(currentDriver);
                case 0 -> System.out.println("Back to main menu...");
                default -> System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }

    private void menu() {
        System.out.println("\n--- DRIVER MENU ---");
        System.out.println("1. Current Booking");
        System.out.println("2. Edit Profile");
        System.out.println("3. Booking History");
        System.out.println("0. Back");
    }

    /**
     * Handles driver login using driver ID.
     */
    private Driver login() {
        while (true) {
            final Long driverId = getLongInput("Enter your Driver ID: ");

            return driverController.get(driverId)
                    .map(driver -> {
                        System.out.println("Welcome, " + driver.getName() + "!");
                        return driver;
                    })
                    .orElseGet(() -> {
                        System.out.println("Driver ID not found. Returning to main menu...");
                        return null;
                    });
        }
    }


    /**
     * Allows driver to edit profile details.
     */
    private void editProfile(final Driver driver) {
        System.out.println("\n--- EDIT PROFILE ---");

        System.out.println("Current Name: " + driver.getName());
        String newName = readString("Enter new name (or press Enter to keep current): ");

        if (!newName.isEmpty()) {
            driver.setName(newName);
        }

        System.out.println("Current Phone: " + driver.getPhoneNo());
        String newPhone = readString("Enter new phone number (or press Enter to keep current): ");

        if (!newPhone.isEmpty()) {
            driver.setPhoneNo(newPhone);
        }

        driverController.update(driver);
        System.out.println("Profile updated successfully!");
    }

    private void viewCurrentBookings(final DriverInterface driver) {
        System.out.println("\n--- YOUR CURRENT BOOKINGS ---");

        if (Objects.isNull(driver)) {
            System.out.println("Invalid driver details.");
            return;
        }

        boolean hasBookings = false;
        for (final Booking booking : bookingController.get()) {

            if (Objects.isNull(booking)){
                continue;
            }

            final TaxiInterface taxi = booking.getTaxi();

            if (Objects.isNull(taxi)) {
                continue;
            }

            final DriverInterface assignedDriver = taxi.getDriver();

            if (Objects.isNull(assignedDriver) || assignedDriver.getId() != driver.getId()) {
                continue;
            }

            if (!booking.isActive()) {
                continue;
            }

            hasBookings = true;
            System.out.printf(
                    "Booking ID: %d, Pickup: %s, Drop: %s, Fare: ₹%.2f, Status: Active%n",
                    booking.getId(),
                    booking.getPickupLocation(),
                    booking.getDropLocation(),
                    booking.getFare()
            );
        }

        if (!hasBookings) {
            System.out.println("No current bookings assigned to you.");
        }
    }

    private void viewBookingHistory(final Driver driver) {
        System.out.println("\n--- YOUR BOOKING HISTORY ---");

        if (Objects.isNull(driver)) {
            System.out.println("Invalid driver details.");
            return;
        }

        boolean hasBookings = false;
        for (final Booking booking : bookingController.get()) {

            if (Objects.isNull(booking)){
                continue;
            }

            final TaxiInterface taxi = booking.getTaxi();

            if (Objects.isNull(taxi)) {
                continue;
            }

            final DriverInterface assignedDriver = taxi.getDriver();

            if (Objects.isNull(assignedDriver) || assignedDriver.getId() != driver.getId()){
                continue;
            }

            hasBookings = true;
            System.out.printf(
                    "Booking ID: %d, Pickup: %s, Drop: %s, Fare: ₹%.2f, Status: %s%n",
                    booking.getId(),
                    booking.getPickupLocation(),
                    booking.getDropLocation(),
                    booking.getFare(),
                    booking.isActive() ? "Active" : "Completed"
            );
        }

        if (!hasBookings) {
            System.out.println("No bookings found for you.");
        }
    }

    // Helper Methods
    private int readInt(final String prompt) {

        while (true) {
            System.out.print(prompt);

            if (input.hasNextInt()) {
                final int value = input.nextInt();

                input.nextLine();
                return value;
            } else {
                System.out.println("Invalid input. Please enter a valid number.");
                input.nextLine();
            }
        }
    }

    private String readString(final String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    private Long getLongInput(final String prompt) {

        while (true) {
            System.out.print(prompt);

            if (input.hasNextLong()) {
                final Long value = input.nextLong();

                input.nextLine();
                return value;
            }
            System.out.println("Invalid input. Please enter a valid number.");
            input.nextLine();
        }
    }
}
