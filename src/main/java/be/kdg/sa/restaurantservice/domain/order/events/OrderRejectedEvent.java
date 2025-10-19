package be.kdg.sa.restaurantservice.domain.order.events;

import be.kdg.sa.restaurantservice.domain.DomainEvent;

import java.util.UUID;

public class OrderRejectedEvent extends DomainEvent {
    public static final String EVENT_TYPE = "OrderRejected";
    private final UUID orderId;

    public OrderRejectedEvent(UUID orderId) {
        super();
        this.orderId = orderId;
    }

    public UUID getOrderId() {
        return orderId;
    }
}
