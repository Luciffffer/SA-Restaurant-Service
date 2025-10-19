package be.kdg.sa.restaurantservice.infrastructure.messaging.events;

import be.kdg.sa.restaurantservice.domain.DomainEvent;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class OrderPlacedMessagingEvent extends DomainEvent {
    public final static String EVENT_TYPE = "OrderPlaced";
    private final UUID orderId;
    private final UUID restaurantId;
    private final List<OrderLineData> orderLines;
    private final Instant createdAt;

    public record OrderLineData(
            UUID dishId,
            int quantity
    ) { }

    @JsonCreator
    public OrderPlacedMessagingEvent(
            @JsonProperty("orderId") String orderId,
            @JsonProperty("restaurantId") String restaurantId,
            @JsonProperty("orderLines") List<OrderLineData> orderLines,
            @JsonProperty("createdAt") Instant createdAt
    ) {
        super();
        this.orderId = UUID.fromString(orderId);
        this.restaurantId = UUID.fromString(restaurantId);
        this.orderLines = orderLines;
        this.createdAt = createdAt;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public UUID getRestaurantId() {
        return restaurantId;
    }

    public List<OrderLineData> getOrderLines() {
        return orderLines;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
