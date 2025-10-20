package be.kdg.sa.restaurantservice.domain.order.events;

import be.kdg.sa.restaurantservice.domain.DomainEvent;

import java.util.UUID;

public class OrderRejectedEvent extends DomainEvent {
    public static final String EVENT_TYPE = "OrderRejected";
    private final UUID orderId;
    private final String reason;

    public OrderRejectedEvent(UUID orderId, String reason) {
        super();
        this.orderId = orderId;
        this.reason = reason;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public String getReason() {
        return reason;
    }
}
