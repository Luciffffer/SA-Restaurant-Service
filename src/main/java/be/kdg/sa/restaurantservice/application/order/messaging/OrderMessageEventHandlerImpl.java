package be.kdg.sa.restaurantservice.application.order.messaging;

import be.kdg.sa.restaurantservice.domain.exceptions.NotFoundException;
import be.kdg.sa.restaurantservice.domain.order.OrderId;
import be.kdg.sa.restaurantservice.domain.order.OrderLine;
import be.kdg.sa.restaurantservice.domain.order.RestaurantOrder;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import be.kdg.sa.restaurantservice.infrastructure.messaging.events.OrderPlacedMessagingEvent;
import be.kdg.sa.restaurantservice.infrastructure.persistence.order.DbRestaurantOrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class OrderMessageEventHandlerImpl implements OrderMessageEventHandler {
    private static final Logger logger = LoggerFactory.getLogger(OrderMessageEventHandlerImpl.class);
    private final DbRestaurantOrderRepository restaurantOrders;

    public OrderMessageEventHandlerImpl(DbRestaurantOrderRepository restaurantOrders) {
        this.restaurantOrders = restaurantOrders;
    }

    @Override
    public void handleOrderPlaced(
            final OrderId orderId,
            final RestaurantId restaurantId,
            final Instant placedAt,
            final List<OrderPlacedMessagingEvent.OrderLineData> lineData
    ) {
        var orderLines = lineData.stream()
                .map(line -> new OrderLine(
                        new DishId(line.dishId()),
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
                orderId,
                restaurantId,
                placedAt,
                orderLines
        );

        restaurantOrders.save(order);
    }

    @Override
    @Transactional
    public void handleOrderPickedUp(final OrderId orderId) {
        try {
            var order = restaurantOrders.findById(orderId)
                    .orElseThrow(() -> new NotFoundException("Order with id" + orderId.value() + "not found"));

            restaurantOrders.delete(order); // End of lifecycle
        } catch (NotFoundException e) {
            logger.error("Order with id {} not found, cannot delete", orderId.value());
            // Do nothing
        }
    }

    @Override
    @Transactional
    public void handleOrderCancelled(
            final OrderId orderId
    ) {
        try {
            var order = restaurantOrders.findById(orderId)
                    .orElseThrow(() -> new NotFoundException("Order with id" + orderId.value() + "not found"));

            restaurantOrders.delete(order); // End of lifecycle
        } catch (NotFoundException e) {
            logger.warn("Order with id {} not found, cannot delete", orderId.value());
            // Do nothing
        }
    }

}
