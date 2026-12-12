
package service;

import java.util.List;
import java.util.Optional;

import Strategy.DriverSelectionStrategy;
import domain.Driver;
import domain.Order;
import observer.DriverNotificationObserver;
import presistance.DriverRepository;

/**
 * Handles the assignment of delivery drivers to orders.
 * Uses a driver selection strategy to choose an available driver
 * and registers a notification observer for the assigned driver.
 */
public class DriverAssignService {

    private final DriverRepository driverRepository;
    private final DriverSelectionStrategy selectionStrategy;
    private final NotificationService notificationService;

    /**
     * Creates a driver assignment service with the required dependencies.
     *
     * @param driverRepository the repository used to retrieve drivers
     * @param selectionStrategy the strategy used to select a driver
     * @param notificationService the service used to send notifications
     * @throws IllegalArgumentException if any dependency is null
     */
    public DriverAssignService(
            DriverRepository driverRepository,
            DriverSelectionStrategy selectionStrategy,
            NotificationService notificationService) {

        if (driverRepository == null) {
            throw new IllegalArgumentException(
                    "Driver repository cannot be null"
            );
        }

        if (selectionStrategy == null) {
            throw new IllegalArgumentException(
                    "Driver selection strategy cannot be null"
            );
        }

        if (notificationService == null) {
            throw new IllegalArgumentException(
                    "Notification service cannot be null"
            );
        }

        this.driverRepository = driverRepository;
        this.selectionStrategy = selectionStrategy;
        this.notificationService = notificationService;
    }

    /**
     * Assigns an available driver to the specified order.
     * Retrieves drivers from the repository, selects one using the configured
     * strategy, registers a notification observer, and marks the driver busy.
     *
     * @param order the order that requires a driver
     * @return the driver assigned to the order
     * @throws IllegalArgumentException if the order is null
     * @throws IllegalStateException if the order already has a driver
     *         or no available driver can be found
     */
    public Driver assignDriver(Order order) {

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null"
            );
        }

        if (order.getAssignedDriver() != null) {
            throw new IllegalStateException(
                    "Order already has an assigned driver"
            );
        }

        List<Driver> drivers = driverRepository.findAll();

        Optional<Driver> selectedDriver =
                selectionStrategy.selectDriver(drivers);

        Driver driver = selectedDriver.orElseThrow(
                () -> new IllegalStateException(
                        "No available driver found"
                )
        );

        DriverNotificationObserver driverObserver =
                new DriverNotificationObserver(
                        notificationService,
                        driver
                );

        order.addObserver(driverObserver);

        order.assignDriver(driver);

        driver.markBusy();

        return driver;
    }
}
