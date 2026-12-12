
package domain;

import java.util.ArrayList;
import java.util.List;
import observer.OrderObserver;

/**
 * Represents a food delivery order.
 * Stores order items, total price, order status, payment status,
 * assigned driver, and registered observers.
 * Manages order status transitions and notifies observers
 * whenever relevant order events occur.
 */
public class Order {

    private final List<OrderItem> items;
    private OrderStatus status;
    private final double total;
    private final int id;
    private final List<OrderObserver> observers = new ArrayList<>();
    private Driver assignedDriver;
    private PaymentStatus paymentStatus;

    /**
     * Creates a new order with the specified ID and items.
     * Initializes the order and payment statuses to PENDING.
     *
     * @param id the unique identifier of the order
     * @param items the list of items included in the order
     * @throws IllegalArgumentException if the items list is null or empty
     */
    public Order(int id, List<OrderItem> items) {

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order cannot be empty");
        }

        this.id = id;
        this.items = items;
        this.status = OrderStatus.PENDING;
        this.paymentStatus = PaymentStatus.PENDING;
        this.total = calculateTotal();
    }

    /**
     * Returns the items included in the order.
     *
     * @return the list of order items
     */
    public List<OrderItem> getItems() {
        return items;
    }

    /**
     * Returns the current status of the order.
     *
     * @return the order status
     */
    public OrderStatus getStatus() {
        return status;
    }

    /**
     * Returns the total price of the order items.
     *
     * @return the total price
     */
    public double getTotal() {
        return total;
    }

    /**
     * Returns the final total of the order.
     *
     * @return the final total, equal to the order total
     */
    public double getFinalTotal() {
        return getTotal();
    }

    /**
     * Returns the unique identifier of the order.
     *
     * @return the order ID
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the current payment status of the order.
     *
     * @return the payment status
     */
    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    /**
     * Updates the payment status of the order.
     *
     * @param paymentStatus the new payment status
     * @throws IllegalStateException if the order has already been delivered
     * @throws IllegalArgumentException if the payment status is null
     */
    public void setPaymentStatus(PaymentStatus paymentStatus) {
        ensureNotDelivered();

        if (paymentStatus == null) {
            throw new IllegalArgumentException(
                    "Payment status cannot be null"
            );
        }

        this.paymentStatus = paymentStatus;
    }

    /**
     * Calculates the total price of all items in the order.
     *
     * @return the sum of item prices multiplied by their quantities
     */
    private double calculateTotal() {
        double sum = 0;

        for (OrderItem orderItem : items) {
            sum += orderItem.getItem().getPrice()
                    * orderItem.getQuantity();
        }

        return sum;
    }

    /**
     * Confirms the order and changes its status to CONFIRMED.
     */
    public void confirmOrder() {
        updateStatus(OrderStatus.CONFIRMED);
    }

    /**
     * Changes the order status to PREPARING.
     */
    public void startPreparing() {
        updateStatus(OrderStatus.PREPARING);
    }

    /**
     * Marks the order as READY for delivery.
     */
    public void markReady() {
        updateStatus(OrderStatus.READY);
    }

    /**
     * Marks the order as OUT_FOR_DELIVERY.
     */
    public void markOutForDelivery() {
        updateStatus(OrderStatus.OUT_FOR_DELIVERY);
    }

    /**
     * Marks the order as DELIVERED.
     */
    public void markDelivered() {
        updateStatus(OrderStatus.DELIVERED);
    }

    /**
     * Cancels the order if its current status is PENDING.
     * Notifies registered observers about the cancellation.
     *
     * @throws IllegalStateException if the order is not PENDING
     */
    public void cancel() {

        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Order cannot be cancelled"
            );
        }

        status = OrderStatus.CANCELLED;

        notifyObservers(
                "Order status changed to CANCELLED"
        );
    }

    /**
     * Updates the order status after validating the transition.
     * Notifies registered observers about the status change.
     *
     * @param newStatus the new status to apply
     * @throws IllegalArgumentException if the new status is null
     * @throws IllegalStateException if the status transition is invalid
     */
    public void updateStatus(OrderStatus newStatus) {

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Order status cannot be null"
            );
        }

        boolean validTransition =
                (status == OrderStatus.PENDING
                        && newStatus == OrderStatus.CONFIRMED)
                || (status == OrderStatus.CONFIRMED
                        && newStatus == OrderStatus.PREPARING)
                || (status == OrderStatus.PREPARING
                        && newStatus == OrderStatus.READY)
                || (status == OrderStatus.READY
                        && newStatus == OrderStatus.OUT_FOR_DELIVERY)
                || (status == OrderStatus.OUT_FOR_DELIVERY
                        && newStatus == OrderStatus.DELIVERED);

        if (!validTransition) {
            throw new IllegalStateException(
                    "Invalid order status transition from "
                            + status + " to " + newStatus
            );
        }

        status = newStatus;

        if (newStatus == OrderStatus.OUT_FOR_DELIVERY) {
            notifyObservers(
                    "Your order is out for delivery"
            );
        } else if (newStatus == OrderStatus.DELIVERED) {
            notifyObservers(
                    "Your order has been delivered"
            );
        } else {
            notifyObservers(
                    "Order status changed to " + newStatus
            );
        }
    }

    /**
     * Returns the driver assigned to this order.
     *
     * @return the assigned driver, or null if no driver is assigned
     */
    public Driver getAssignedDriver() {
        return assignedDriver;
    }

    /**
     * Assigns an available driver to the order.
     * Notifies registered observers after successful assignment.
     *
     * @param driver the driver to assign
     * @throws IllegalStateException if the order has already been delivered
     * @throws IllegalArgumentException if the driver is null or unavailable
     */
    public void assignDriver(Driver driver) {

        ensureNotDelivered();

        if (driver == null) {
            throw new IllegalArgumentException(
                    "Driver cannot be null"
            );
        }

        if (!driver.isAvailable()) {
            throw new IllegalArgumentException(
                    "Driver is not available"
            );
        }

        this.assignedDriver = driver;

        notifyObservers(
                "Driver " + driver.getName()
                        + " assigned to order"
        );
    }

    /**
     * Registers an observer to receive order notifications.
     *
     * @param observer the observer to register
     */
    public void addObserver(OrderObserver observer) {
        observers.add(observer);
    }

    /**
     * Sends a notification message to all registered observers.
     *
     * @param message the notification message
     */
    private void notifyObservers(String message) {

        for (OrderObserver observer : observers) {
            observer.update(this, message);
        }
    }

    /**
     * Checks whether the order can still be modified.
     *
     * @throws IllegalStateException if the order has been delivered
     */
    private void ensureNotDelivered() {

        if (status == OrderStatus.DELIVERED) {
            throw new IllegalStateException(
                    "Delivered order cannot be modified"
            );
        }
    }

}
