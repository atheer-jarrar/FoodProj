package service;

import domain.Order;
import domain.Restaurant;
import domain.User;
import observer.CustomerNotificationObserver;
import observer.RestaurantNotificationObserver;
import presistance.OrderRepository;

/**
 * Provides services for managing customer orders.
 * Handles order placement, validation, notification observer registration,
 * saving orders, and order cancellation.
 */
public class OrderService {

    private final OrderRepository orderRepository;
    private final NotificationService notificationService;

    /**
     * Creates an OrderService with the required dependencies.
     *
     * @param orderRepository the repository used to save and retrieve orders
     * @param notificationService the service used to send notifications
     * @throws IllegalArgumentException if either dependency is null
     */
    public OrderService(
            OrderRepository orderRepository,
            NotificationService notificationService) {

        if (orderRepository == null) {
            throw new IllegalArgumentException(
                    "Order repository cannot be null"
            );
        }

        if (notificationService == null) {
            throw new IllegalArgumentException(
                    "Notification service cannot be null"
            );
        }

        this.orderRepository = orderRepository;
        this.notificationService = notificationService;
    }

    /**
     * Places a new order after validating the restaurant, customer,
     * delivery distance, minimum order value, and delivery address.
     * Registers notification observers for the customer and restaurant,
     * then saves the order in the repository.
     *
     * @param order the order to be placed
     * @param restaurant the restaurant receiving the order
     * @param customer the customer who placed the order
     * @param deliveryDistance the distance between the restaurant and delivery location
     * @param address the customer's delivery address
     * @return the placed order
     * @throws IllegalArgumentException if any required object is null,
     *         the restaurant is closed, the delivery distance exceeds
     *         the allowed range, the order value is below the minimum,
     *         or the delivery address is invalid
     */
    public Order placeOrder(
            Order order,
            Restaurant restaurant,
            User customer,
            double deliveryDistance,
            String address) {

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null"
            );
        }

        if (restaurant == null) {
            throw new IllegalArgumentException(
                    "Restaurant cannot be null"
            );
        }

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer cannot be null"
            );
        }

        if (!restaurant.isOpen()) {
            throw new IllegalArgumentException(
                    "Restaurant is closed"
            );
        }

        if (deliveryDistance > restaurant.getMaxDeliveryDistance()) {
            throw new IllegalArgumentException(
                    "Restaurant is outside the delivery zone"
            );
        }

        if (order.getTotal() < restaurant.getMinimumOrderValue()) {
            throw new IllegalArgumentException(
                    "Order is below the minimum order value"
            );
        }

        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Invalid delivery address"
            );
        }

        CustomerNotificationObserver customerObserver =
                new CustomerNotificationObserver(
                        notificationService,
                        customer
                );

        RestaurantNotificationObserver restaurantObserver =
                new RestaurantNotificationObserver(
                        notificationService,
                        restaurant
                );

        order.addObserver(customerObserver);
        order.addObserver(restaurantObserver);

        orderRepository.save(order);

        return order;
    }

    /**
     * Cancels an existing order using its ID.
     *
     * @param orderId the unique identifier of the order to cancel
     * @throws IllegalArgumentException if no order with the specified ID exists
     */
    public void cancelOrder(int orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                    new IllegalArgumentException("Order not found")
                );

        order.cancel();
    }
}