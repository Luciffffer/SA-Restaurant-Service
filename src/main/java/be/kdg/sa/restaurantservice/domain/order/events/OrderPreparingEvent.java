package be.kdg.sa.restaurantservice.domain.order.events;

import be.kdg.sa.restaurantservice.domain.DomainEvent;

import java.util.UUID;

public class OrderPreparingEvent extends DomainEvent {
    public static final String EVENT_TYPE = "OrderPreparing";
    private final UUID orderId;

    public OrderPreparingEvent(UUID orderId) {
        super();
        this.orderId = orderId;
    }

    public UUID getOrderId() {
        return orderId;
    }
}
