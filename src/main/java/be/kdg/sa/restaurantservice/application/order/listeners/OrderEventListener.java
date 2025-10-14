package be.kdg.sa.restaurantservice.application.order.listeners;

import be.kdg.sa.restaurantservice.application.order.listeners.contracts.OrderCreatedEvent;
import be.kdg.sa.restaurantservice.application.order.listeners.contracts.OrderPickedUpEvent;
import be.kdg.sa.restaurantservice.domain.exceptions.NotFoundException;
import be.kdg.sa.restaurantservice.infrastructure.messaging.RabbitMQTopology;
import be.kdg.sa.restaurantservice.domain.order.OrderId;
import be.kdg.sa.restaurantservice.domain.order.OrderLine;
import be.kdg.sa.restaurantservice.domain.order.RestaurantOrder;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import be.kdg.sa.restaurantservice.infrastructure.persistence.order.DbRestaurantOrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// Part of the application layer because it handles events AND executes tasks

@Component
public class OrderEventListener {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventListener.class);

    private final DbRestaurantOrderRepository restaurantOrders;

    public OrderEventListener(DbRestaurantOrderRepository restaurantOrders) {
        this.restaurantOrders = restaurantOrders;
    }

    @RabbitListener(queues = RabbitMQTopology.RESTAURANT_ORDER_PLACED_QUEUE)
    void onOrderCreated(OrderCreatedEvent event) {
        logger.info("Received OrderCreatedEvent: {}", event.orderId());

        var orderLines = event.orderLines().stream()
                .map(line -> new OrderLine(
                        new DishId(line.productId()),
                        line.quantity()
                ))
                .toList();

        // Start of the Order lifecycle in the Restaurant Service
        // - Create a new RestaurantOrder with status PENDING
        // - Accept/Reject the order (change status to ACCEPTED or REJECTED)
        // - Mark order preparing (change status to PREPARING)
        // - Mark order ready for pickup (change status to READY_FOR_PICKUP)
        // - Lifecycle ends after the order was picked up (delete the order)

        var order = RestaurantOrder.create(
                new OrderId(event.orderId()),
                new RestaurantId(event.restaurantId()),
                orderLines
        );

        restaurantOrders.save(order);
    }

    @Transactional
    @RabbitListener(queues = RabbitMQTopology.RESTAURANT_DELIVERY_ASSIGNMENT_PICKED_UP_QUEUE)
    void onOrderPickedUp(OrderPickedUpEvent event) {
        logger.info("Received OrderPickedUpEvent: {}", event.orderId());

        try {
            var order = restaurantOrders.findById(new OrderId(event.orderId()))
                    .orElseThrow(() -> new NotFoundException("Order with id" + event.orderId() + "not found"));

            restaurantOrders.delete(order); // End of lifecycle
        } catch (NotFoundException e) {
            logger.error("Order with id {} not found, cannot delete", event.orderId());
            // Do nothing
        }
    }

}
