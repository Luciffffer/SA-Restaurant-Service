package be.kdg.sa.restaurantservice.api.order.dto;

import be.kdg.sa.restaurantservice.domain.order.OrderLine;

import java.util.UUID;

public record OrderLineDto(
        UUID dishId,
        int quantity
) {
    public static OrderLineDto from(OrderLine orderLine) {
        return new OrderLineDto(orderLine.dishId().value(), orderLine.quantity());
    }
}
