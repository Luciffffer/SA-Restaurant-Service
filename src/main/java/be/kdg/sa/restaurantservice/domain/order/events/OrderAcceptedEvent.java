package be.kdg.sa.restaurantservice.domain.order.events;

import be.kdg.sa.restaurantservice.api.restaurant.dto.AddressDto;
import be.kdg.sa.restaurantservice.domain.DomainEvent;

import java.util.UUID;

public class OrderAcceptedEvent extends DomainEvent {
    private final UUID orderId;
    private final UUID restaurantId;

    public OrderAcceptedEvent(
            UUID orderId,
            UUID restaurantId
    ) {
        super();
        this.orderId = orderId;
        this.restaurantId = restaurantId;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public UUID getRestaurantId() {
        return restaurantId;
    }
}
