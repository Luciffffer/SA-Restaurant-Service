package be.kdg.sa.restaurantservice.api.order.dto;

import be.kdg.sa.restaurantservice.domain.order.RestaurantOrder;

import java.util.List;
import java.util.UUID;

public record RestaurantOrderDto(
        UUID orderId,
        UUID restaurantId,
        List<OrderLineDto> dishes,
        String status
) {
    public static RestaurantOrderDto from(RestaurantOrder order) {
        return new RestaurantOrderDto(
                order.getOrderId().value(),
                order.getRestaurantId().value(),
                order.getOrderLines().stream()
                        .map(OrderLineDto::from)
                        .toList(),
                order.getStatus().name()
        );
    }
}
