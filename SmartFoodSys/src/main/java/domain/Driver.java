
package domain;

/**
 * Represents a delivery driver in the food delivery system.
 * Stores the driver's personal information, availability status,
 * distance to the restaurant, and estimated delivery time.
 */
public class Driver {

    private final int id;
    private final String name;
    private final String email;
    private DriverStatus status;
    private final double distanceToRestaurant;
    private final double estimatedDeliveryMinutes;

    /**
     * Creates a new driver with the specified information.
     *
     * @param id the driver's unique identifier
     * @param name the driver's name
     * @param email the driver's email address
     * @param distanceToRestaurant the distance to the restaurant
     * @param estimatedDeliveryMinutes the estimated delivery time in minutes
     * @throws IllegalArgumentException if the name or email is empty,
     *         or if the distance or delivery time is negative
     */
    public Driver(
            int id,
            String name,
            String email,
            double distanceToRestaurant,
            double estimatedDeliveryMinutes) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Driver name is required"
            );
        }

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Driver email is required"
            );
        }

        if (distanceToRestaurant < 0) {
            throw new IllegalArgumentException(
                    "Distance cannot be negative"
            );
        }

        if (estimatedDeliveryMinutes < 0) {
            throw new IllegalArgumentException(
                    "Time cannot be negative"
            );
        }

        this.id = id;
        this.name = name;
        this.email = email;
        this.distanceToRestaurant = distanceToRestaurant;
        this.estimatedDeliveryMinutes = estimatedDeliveryMinutes;
        this.status = DriverStatus.AVAILABLE;
    }

    /**
     * Returns the driver's unique identifier.
     *
     * @return the driver's ID
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the driver's name.
     *
     * @return the driver's name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the driver's email address.
     *
     * @return the driver's email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Returns the current availability status of the driver.
     *
     * @return the driver's status
     */
    public DriverStatus getStatus() {
        return status;
    }

    /**
     * Returns the distance from the driver to the restaurant.
     *
     * @return the distance to the restaurant
     */
    public double getDistanceToRestaurant() {
        return distanceToRestaurant;
    }

    /**
     * Returns the estimated delivery time.
     *
     * @return the estimated delivery time in minutes
     */
    public double getEstiDeliveryMin() {
        return estimatedDeliveryMinutes;
    }

    /**
     * Checks whether the driver is currently available.
     *
     * @return true if the driver is available, otherwise false
     */
    public boolean isAvailable() {
        return status == DriverStatus.AVAILABLE;
    }

    /**
     * Changes the driver's status to BUSY.
     */
    public void markBusy() {
        status = DriverStatus.BUSY;
    }

}
