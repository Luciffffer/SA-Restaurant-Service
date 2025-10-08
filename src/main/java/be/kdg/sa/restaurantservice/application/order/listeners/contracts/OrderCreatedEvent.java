package be.kdg.sa.restaurantservice.application.order.listeners.contracts;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderCreatedEvent(
        UUID orderId,
        UUID restaurantId,
        List<OrderLineData> orderLines,
        LocalDateTime createdAt
) {
    public record OrderLineData(
            UUID productId,
            int quantity
    ) { }
}
