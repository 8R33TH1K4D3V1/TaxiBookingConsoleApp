package com.taxibooking.view;

import com.taxibooking.controller.DriverController;
import com.taxibooking.controller.TaxiController;
import com.taxibooking.model.Driver;
import com.taxibooking.model.DriverInterface;
import com.taxibooking.model.Taxi;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;

/**
 * Admin menu for managing taxis and drivers.
 */
public class AdminMenu {

    private final Scanner input = new Scanner(System.in);
    private final TaxiController taxiController;
    private final DriverController driverController;

    public AdminMenu(final TaxiController taxiController,
                     final DriverController driverController) {
        this.taxiController = taxiController;
        this.driverController = driverController;
    }

    /** Runs the main admin menu loop */
    public void displayMenu() {
        if (!adminLogin()) {
            System.out.println("Access denied. Returning to main menu.");
            return;
        }

        while (true) {
            displayAdminMenu();
            final int choice = getIntInput("Enter choice: ");

            switch (choice) {
                case 1 -> addDriver();
                case 2 -> addTaxiWithDriver();
                case 3 -> viewAllTaxis();
                case 4 -> removeTaxi();
                case 5 -> removeDriver();
                case 0 -> {
                    System.out.println("Exiting Admin Menu...");
                    return;
                }
                default -> System.out.println("Invalid choice! Try again.");
            }
        }
    }

    private void displayAdminMenu() {
        System.out.println("""
                \n--- Admin Menu ---
                1. Register Driver
                2. Register Taxi
                3. View All Taxis
                4. Remove Taxi
                5. Remove Driver
                0. Exit""");
    }

    private boolean adminLogin() {
        System.out.print("Enter Admin username: ");
        final String username = input.nextLine().trim();

        System.out.print("Enter Admin password: ");
        final String password = input.nextLine().trim();

        return Objects.equals(username, "admin") && Objects.equals(password, "admin123");
    }

    //** Adds a new Driver */
    private void addDriver() {
        System.out.println("\n--- Register Driver ---");
        final Driver driver = new Driver();

        System.out.print("Enter Driver Name: ");
        driver.setName(input.nextLine());

        while (true) {
            System.out.print("Enter Driver Phone: ");
            final String phoneToCheck = input.nextLine().trim();

            boolean exists = driverController.get().stream()
                    .anyMatch(existingDriver -> existingDriver.getPhoneNo().equals(phoneToCheck));

            if (exists) {
                System.out.println("Phone number already registered. Please enter a different one.");
            } else {
                driver.setPhoneNo(phoneToCheck);
                break;
            }
        }

        driver.setRating(0.0);

        Optional<Long> driverAdded = driverController.add(driver);

        if (driverAdded.isPresent()) {
            System.out.println("Driver registered successfully! Driver ID: " + driverAdded.get());
        } else {
            System.out.println("Driver registration failed.");
        }
    }


    /** Adds a new Driver and Taxi together */
    private void addTaxiWithDriver() {
        System.out.println("\n--- Register Taxi with Driver ---");
        final Driver driver = new Driver();

        driver.setName(getStringInput("Enter Driver Name: "));
        driver.setPhoneNo(getStringInput("Enter Driver Phone: "));
        driver.setRating(0.0);

        Optional<Long> driverAddedId = driverController.add(driver);

        if (driverAddedId.isEmpty()) {
            System.out.println("Failed to add driver. Taxi registration aborted.");
            return;
        }

        System.out.println("Driver registered successfully. Driver ID: " + driverAddedId.get());

        final Taxi taxi = new Taxi();
        taxi.setDriver(driver);

        int seatCount;
        while (true) {
            seatCount = getIntInput("Enter No of Seats (4 / 6 / 7): ");
            if (seatCount == 4 || seatCount == 6 || seatCount == 7) {
                break;
            }
            System.out.println("Invalid seat count. Please enter 4, 6, or 7.");
        }

        taxi.setSeater(seatCount);
        taxi.setAcAvailable(getYesNoInput("Is AC available? (Yes/No): "));
        taxi.setAvailable(true);

        Optional<Long> taxiAddedId = taxiController.add(taxi);

        if (taxiAddedId.isPresent()) {
            System.out.println("Taxi registered successfully with the driver. Taxi ID: " + taxiAddedId.get());
        } else {
            System.out.println("Failed to register Taxi.");
        }
    }


    private void viewAllTaxis() {
        System.out.println("\n--- All Taxis ---");
        final Collection<Taxi> allTaxis = taxiController.get();

        if (Objects.isNull(allTaxis) || allTaxis.isEmpty()) {
            System.out.println("No taxis available.");
            return;
        }

        allTaxis.stream()
                .filter(Objects::nonNull)
                .forEach(taxi -> {
                    final DriverInterface driver = taxi.getDriver();

                    System.out.printf(
                            "Taxi ID: %d | Driver: %s | Phone: %s | Rating: %.1f | Seater: %d | AC: %s | Available: %s%n",
                            taxi.getId(),
                            Objects.isNull(driver) ? "Not Assigned" : driver.getName(),
                            Objects.isNull(driver) ? "N/A" : driver.getPhoneNo(),
                            Objects.isNull(driver) ? 0.0 : driver.getRating(),
                            taxi.getSeater(),
                            taxi.isAcAvailable() ? "Yes" : "No",
                            taxi.isAvailable() ? "Yes" : "No"
                    );
                });
    }

    private void removeTaxi() {
        final Long taxiId = getLongInput("Enter Taxi ID to remove: ");
        final boolean removed = taxiController.remove(taxiId);

        if (removed) {
            System.out.printf("Taxi ID %d is removed successfully.%n", taxiId);
        } else {
            System.out.printf("Taxi ID %d not found.%n", taxiId);
        }
    }

    private void removeDriver() {
        final Long driverId = getLongInput("Enter Driver ID to remove: ");
        final boolean removed = driverController.remove(driverId);

        if (removed) {
            System.out.printf("Driver ID %d is removed successfully.%n", driverId);
        } else {
            System.out.printf("Driver ID %d not found.%n", driverId);
        }
    }

    // 🔹 Helper Methods
    private int getIntInput(final String prompt) {

        while (true) {
            System.out.print(prompt);

            if (input.hasNextInt()) {
                final int value = input.nextInt();

                input.nextLine();
                return value;
            }
            System.out.println("Invalid input. Please enter a valid number.");
            input.nextLine();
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

    private String getStringInput(final String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    private boolean getYesNoInput(final String prompt) {
        while (true) {
            System.out.print(prompt);
            final String response = input.nextLine().trim().toLowerCase();

            if (response.equals("yes")){
                return true;
            }

            if (response.equals("no")){
                return false;
            }
            System.out.println("Invalid input. Please enter Yes or No.");
        }
    }
}
