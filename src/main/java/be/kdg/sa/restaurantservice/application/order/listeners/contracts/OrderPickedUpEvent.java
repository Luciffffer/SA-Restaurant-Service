package be.kdg.sa.restaurantservice.application.order.listeners.contracts;

import java.util.UUID;

public record OrderPickedUpEvent(
        UUID orderId
) {
}
