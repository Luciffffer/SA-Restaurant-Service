package be.kdg.sa.restaurantservice.application.order.messaging;

import be.kdg.sa.restaurantservice.domain.order.OrderId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import be.kdg.sa.restaurantservice.infrastructure.messaging.events.OrderPlacedMessagingEvent;

import java.time.Instant;
import java.util.List;

public interface OrderMessageEventHandler {
    void handleOrderPlaced(
            OrderId orderId,
            RestaurantId restaurantId,
            Instant placedAt,
            List<OrderPlacedMessagingEvent.OrderLineData> lineData
    );
    void handleOrderPickedUp(OrderId orderId);
    void handleOrderCancelled(OrderId orderId);
}
