package be.kdg.sa.restaurantservice.domain.order.events;

import be.kdg.sa.restaurantservice.domain.DomainEvent;

import java.util.UUID;

public class OrderReadyForPickupEvent extends DomainEvent {
    public static final String EVENT_TYPE = "OrderReadyForPickup";
    private final UUID orderId;

    public OrderReadyForPickupEvent(UUID orderId) {
        super();
        this.orderId = orderId;
    }

    public UUID getOrderId() {
        return orderId;
    }
}
