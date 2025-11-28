package com.taxibooking.view;

import com.taxibooking.controller.BookingController;
import com.taxibooking.controller.FareController;
import com.taxibooking.controller.TaxiController;
import com.taxibooking.model.*;

import java.util.Scanner;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Objects;

/**
 * Handles all customer interactions in the taxi booking system.
 * View Customer Details
 */
public class CustomerMenu {

    private final TaxiController taxiController;
    private final BookingController bookingController;
    private final FareController fareController;

    private final Collection<Customer> customerList = new ArrayList<>();
    private final Scanner input = new Scanner(System.in);

    public CustomerMenu(final BookingController bookingController,final FareController fareController,final TaxiController taxiController) {
        this.taxiController = taxiController;
        this.bookingController = bookingController;
        this.fareController= fareController;
    }

    /** Runs the customer menu loop */
    public void displayMenu() {
        final Customer currentCustomer = login();
        int choice;

        do {
            menu();
            choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> viewTaxis();
                case 2 -> bookTaxi(currentCustomer);
                case 3 -> viewBookingHistory(currentCustomer);
                case 4 -> endBooking(currentCustomer);
                case 5 -> rateDriver(currentCustomer);
                case 6 -> calculateFare();
                case 0 -> System.out.println("Back to main menu...");
                default -> System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }
    /** Handles customer login or registration */
    private Customer login() {

        while (true) {
            final Long customerId = getLongInput("Enter your Customer ID: ");
            final Customer existingCustomer = customerList.stream()
                    .filter(customer -> customer.getId() == customerId)
                    .findFirst()
                    .orElse(null);

            if (Objects.nonNull(existingCustomer)) {
                System.out.println("\nWelcome back, " + existingCustomer.getName() + "!\n");
                return existingCustomer;
            }

            System.out.print("Enter your Name: ");
            final String customerName = input.nextLine().trim();
            final Customer newCustomer = new Customer();

            newCustomer.setId(customerId);
            newCustomer.setName(customerName);
            customerList.add(newCustomer);

            System.out.println("\nWelcome, " + newCustomer.getName() + "!\n");
            return newCustomer;
        }
    }

    /** Displays customer menu options */
    private void menu() {
        System.out.println("\n--- CUSTOMER MENU ---");
        System.out.println("1. View Taxis");
        System.out.println("2. Book Taxi");
        System.out.println("3. View Booking History");
        System.out.println("4. End Booking");
        System.out.println("5. Rate Driver");
        System.out.println("6. Fare Calculation");
        System.out.println("0. Back");
    }
    /** Displays all taxis with assigned drivers */
    private void viewTaxis() {
        final Collection<Taxi> taxis = taxiController.get();

        if (taxis.isEmpty()) {
            System.out.println("No taxis registered yet.");
            return;
        }

        final StringBuilder taxisInfo = new StringBuilder("\n--- AVAILABLE TAXIS WITH DRIVERS ---\n");

        taxis.stream()
                .filter(taxi -> Objects.nonNull(taxi.getDriver()))
                .forEach(taxi -> {
                    final DriverInterface driver = taxi.getDriver();

                    taxisInfo.append(String.format(
                            "Taxi ID: %d | Driver: %s | Phone: %s | Rating: %.1f | Seater: %d | AC: %s | Available: %s%n",
                            taxi.getId(),
                            driver.getName(),
                            driver.getPhoneNo(),
                            driver.getRating(),
                            taxi.getSeater(),
                            taxi.isAcAvailable() ? "Yes" : "No",
                            taxi.isAvailable() ? "Yes" : "No"
                    ));
                });

        System.out.print(taxisInfo);
    }

    /** Books a taxi for the given customer */
    private void bookTaxi(final Customer customer) {
        final Collection<Taxi> taxis = taxiController.get();

        if (taxis.isEmpty()) {
            System.out.println("No taxis available to book.");
            return;
        }

        int seatCount;

        while (true) {
            seatCount = readInt("Enter number of seats (4, 6, or 7): ");

            if (seatCount == 4 || seatCount == 6 || seatCount == 7) {
                break;
            }

            System.out.println("Invalid input. Enter 4, 6, or 7.");
        }

        final boolean acRequired = readYesNo("Is AC available? (Yes/No): ");
        final int finalSeatCount = seatCount;
        final Collection<Taxi> availableTaxis = taxis.stream()
                .filter(taxi -> taxi.isAvailable()
                        && taxi.getSeater() == finalSeatCount
                        && (acRequired ? taxi.isAcAvailable() : !taxi.isAcAvailable()))
                .toList();

        if (availableTaxis.isEmpty()) {
            System.out.println("No taxis match your requirement.");
            return;
        }

        System.out.println("\nAvailable taxis:");
        availableTaxis.forEach(taxi -> {
            final DriverInterface driver = taxi.getDriver();

            System.out.printf("Taxi ID: %d | Driver: %s | Rating: %.1f%n",
                    taxi.getId(),
                    Objects.isNull(driver) ? "Not assigned" : driver.getName(),
                    Objects.isNull(driver) ? 0.0 : driver.getRating());
        });

        final Long taxiId = getLongInput("Enter Taxi ID to book: ");
        final Taxi selectedTaxi = availableTaxis.stream()
                .filter(taxi -> taxi.getId() == taxiId)
                .findFirst()
                .orElse(null);

        if (Objects.isNull(selectedTaxi)) {
            System.out.println("Invalid Taxi ID.");
            return;
        }

        System.out.print("Pickup location: ");
        final String pickupLocation = input.nextLine();

        System.out.print("Drop location: ");
        final String dropLocation = input.nextLine();
        final double distance = readDouble("Distance (km): ");
        final double fare = fareController.get(distance, selectedTaxi.isAcAvailable(), selectedTaxi.getSeater());
        final Booking booking = new Booking();

        booking.setTaxi(selectedTaxi);
        booking.setCustomer(customer);
        booking.setPickupLocation(pickupLocation);
        booking.setDropLocation(dropLocation);
        booking.setFare(fare);
        booking.setDistance(distance);
        booking.setActive(true);
        bookingController.book(booking);
        System.out.printf("Taxi booked successfully! Fare: ₹%.2f%n", fare);
    }

    private void viewBookingHistory(final Customer customer) {
        final Collection<Booking> bookings = bookingController.get(customer.getId());

        if (bookings.isEmpty()) {
            System.out.println("\nNo bookings found.");
            return;
        }

        final StringBuilder info = new StringBuilder("\n--- YOUR BOOKING HISTORY ---\n");

        for (final Booking booking : bookings) {
            final TaxiInterface taxi = booking.getTaxi();
            final DriverInterface driver = (Objects.isNull(taxi)) ? null : taxi.getDriver();
            final Long taxiId = (Objects.isNull(taxi)) ? 0L : taxi.getId();
            final String driverName = (Objects.isNull(driver)) ? "Not assigned" : driver.getName();

            info.append(String.format(
                    "Booking ID: %d | Taxi ID: %d | Driver: %s | Fare: ₹%.2f | Status: %s%n",
                    booking.getId(),
                    taxiId,
                    driverName,
                    booking.getFare(),
                    booking.isActive() ? "Active" : "Completed"
            ));
        }

        System.out.print(info);
    }

    private void rateDriver(final Customer customer) {
        final Collection<Booking> bookings = bookingController.get(customer.getId());
        final Collection<Booking> completedBookings = bookings.stream()
                .filter(booking -> !booking.isActive() && Objects.nonNull(booking.getTaxi()) && Objects.nonNull(booking.getTaxi().getDriver()))
                .toList();

        if (completedBookings.isEmpty()) {
            System.out.println("No completed bookings available to rate.");
            return;
        }

        final StringBuilder completedInfo = new StringBuilder("\n--- COMPLETED BOOKINGS ---\n");
        completedBookings.forEach(booking -> {
            final TaxiInterface taxi = booking.getTaxi();
            final DriverInterface driver = taxi.getDriver();

            completedInfo.append(String.format(
                    "Booking ID: %d | Taxi ID: %d | Driver: %s | Rating: %.1f%n",
                    booking.getId(),
                    (Objects.isNull(taxi)) ? 0L : taxi.getId(),
                    driver.getName(),
                    driver.getRating()
            ));
        });
        System.out.print(completedInfo);

        final Long taxiId = getLongInput("Enter Taxi ID to rate: ");
        final boolean validTaxi = completedBookings.stream()
                .anyMatch(booking -> Objects.nonNull(booking.getTaxi()) && booking.getTaxi().getId() == taxiId);

        if (!validTaxi) {
            System.out.println("Invalid Taxi ID. You can only rate completed bookings.");
            return;
        }

        double rating;

        while (true) {
            rating = readDouble("Enter rating (0.0 - 5.0): ");

            if (rating >= 0.0 && rating <= 5.0) {
                break;
            }
            System.out.println("Invalid rating. Please enter between 0.0 and 5.0.");
        }

        bookingController.rate(customer.getId(), taxiId, rating);
        System.out.println("Thank you for rating your driver!");
    }

    /** Ends an active booking */
    private boolean endBooking(final Customer customer) {
        final Long bookingId = getLongInput("Enter Booking ID to end: ");

        final boolean removed = bookingController.remove(bookingId);

        if (removed) {
            System.out.println("Booking ended successfully.");
            return true;
        } else {
            System.out.println("Invalid Booking ID! Unable to end booking.");
            return false;
        }
    }

    /** Calculates fare estimate */
    private void calculateFare() {
        final double distance = readDouble("Enter distance (km): ");
        final boolean acRequired = readYesNo("AC required? (Yes/No): ");

        int seater;

        while (true) {
            seater = readInt("Enter number of seats (4, 6, or 7): ");

            if (seater == 4 || seater == 6 || seater == 7) {
                break;
            }

            System.out.println("Invalid input. Enter 4, 6, or 7.");
        }

        final double fare = fareController.get(distance, acRequired, seater);

        System.out.printf("Estimated Fare: ₹%.2f%n", fare);
    }

    /* ======== SAFE INPUT HELPERS ======== */
    private int readInt(final String message) {

        while (true) {
            System.out.print(message);

            if (input.hasNextInt()) {
                final int value = input.nextInt();

                input.nextLine();
                return value;
            } else {
                System.out.println("Invalid input. Please enter a number.");
                input.nextLine();
            }
        }
    }

    private double readDouble(final String message) {

        while (true) {
            System.out.print(message);

            if (input.hasNextDouble()) {
                final double value = input.nextDouble();

                input.nextLine();
                return value;
            } else {
                System.out.println("Invalid input. Please enter a numeric value.");
                input.nextLine();
            }
        }
    }

    private boolean readYesNo(final String message) {

        while (true) {
            System.out.print(message);
            final String response = input.nextLine().trim().toLowerCase();

            if (Objects.equals(response, "yes")) {
                return true;
            }

            if (Objects.equals(response, "no")){
                return false;
            }

            System.out.println("Invalid input. Please enter 'Yes' or 'No'.");
        }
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
