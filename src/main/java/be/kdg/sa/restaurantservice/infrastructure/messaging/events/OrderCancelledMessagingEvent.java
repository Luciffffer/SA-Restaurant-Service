package be.kdg.sa.restaurantservice.infrastructure.messaging.events;

import be.kdg.sa.restaurantservice.domain.DomainEvent;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public class OrderCancelledMessagingEvent extends DomainEvent {
    public static final String EVENT_TYPE = "OrderCancelled";
    private final UUID orderId;

    @JsonCreator
    public OrderCancelledMessagingEvent(
            @JsonProperty("orderId") String orderId
    ) {
        super();
        this.orderId = UUID.fromString(orderId);
    }

    public UUID getOrderId() {
        return orderId;
    }
}
