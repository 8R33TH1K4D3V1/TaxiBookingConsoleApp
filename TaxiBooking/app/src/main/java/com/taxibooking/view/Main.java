package com.taxibooking.view;

import com.taxibooking.controller.*;

import com.taxibooking.view.CustomerMenu;
import com.taxibooking.view.DriverMenu;


public class Main {

    private final BookingController bookingController;
    private final FareController fareController;
    private final TaxiController taxiController;
    private final DriverController driverController;
    private final CustomerMenu customerMenu;
    private final DriverMenu driverMenu;
    private final AdminMenu adminMenu;
    private final MainMenu mainMenu;

    public Main() {
        this.bookingController = BookingController.getInstance();
        this.taxiController = TaxiController.getInstance();
        this.driverController = DriverController.getInstance();
        this.fareController = FareController.getInstance();
        this.customerMenu= new CustomerMenu(bookingController,fareController,taxiController);
        this.driverMenu = new DriverMenu(bookingController, driverController);
        this.adminMenu = new AdminMenu(taxiController,driverController);
        this.mainMenu = new MainMenu(customerMenu, adminMenu, driverMenu);
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.mainMenu.displayMenu();
    }
}

