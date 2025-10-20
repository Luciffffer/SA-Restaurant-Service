package be.kdg.sa.restaurantservice.infrastructure.messaging.listeners;

import be.kdg.sa.restaurantservice.application.order.messaging.OrderMessageEventHandler;
import be.kdg.sa.restaurantservice.domain.DomainEvent;
import be.kdg.sa.restaurantservice.domain.order.OrderId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import be.kdg.sa.restaurantservice.infrastructure.messaging.EventTypeBasedMessageConverter;
import be.kdg.sa.restaurantservice.infrastructure.messaging.RabbitMQTopology;
import be.kdg.sa.restaurantservice.infrastructure.messaging.events.OrderCancelledMessagingEvent;
import be.kdg.sa.restaurantservice.infrastructure.messaging.events.OrderPickedUpMessagingEvent;
import be.kdg.sa.restaurantservice.infrastructure.messaging.events.OrderPlacedMessagingEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQOrderEventListener {
    private static final Logger log = LoggerFactory.getLogger(RabbitMQOrderEventListener.class);
    private final OrderMessageEventHandler orderMessageEventHandler;

    public RabbitMQOrderEventListener(OrderMessageEventHandler orderMessageEventHandler) {
        this.orderMessageEventHandler = orderMessageEventHandler;
    }

    @RabbitListener(queues = {RabbitMQTopology.RESTAURANT_ORDER_QUEUE, RabbitMQTopology.RESTAURANT_DELIVERY_QUEUE})
    void onOrderEvent(DomainEvent message) {
        log.info("Received order event: {}", message);

        switch (message) {
            case OrderPlacedMessagingEvent event -> this.orderMessageEventHandler.handleOrderPlaced(
                    new OrderId(event.getOrderId()),
                    new RestaurantId(event.getRestaurantId()),
                    event.getCreatedAt(),
                    event.getOrderLines()
            );
            case OrderPickedUpMessagingEvent event ->
                    this.orderMessageEventHandler.handleOrderPickedUp(new OrderId(event.getOrderId()));
            case OrderCancelledMessagingEvent event -> this.orderMessageEventHandler.handleOrderCancelled(
                            new OrderId(event.getOrderId())
                    );
            default -> {
                log.warn("Received unknown order event type: {}", message.getClass().getName());
                throw new IllegalArgumentException("Received unknown order event type: " + message.getClass().getName());
            }
        }
    }

}
