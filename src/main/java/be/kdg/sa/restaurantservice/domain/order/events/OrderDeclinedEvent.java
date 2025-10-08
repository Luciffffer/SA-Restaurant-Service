package be.kdg.sa.restaurantservice.domain.order.events;

import be.kdg.sa.restaurantservice.domain.DomainEvent;

import java.util.UUID;

public class OrderDeclinedEvent extends DomainEvent {
    private final UUID orderId;

    public OrderDeclinedEvent(UUID orderId) {
        super();
        this.orderId = orderId;
    }

    public UUID getOrderId() {
        return orderId;
    }
}
