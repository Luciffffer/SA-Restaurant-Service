package be.kdg.sa.restaurantservice.api.restaurant.dto;

import be.kdg.sa.restaurantservice.domain.restaurant.Restaurant;

import java.util.List;
import java.util.UUID;

public record RestaurantDishesResponse(
        UUID restaurantId,
        int draftCount,
        long publishedCount,
        List<DishDto> dishes
) {
    public static RestaurantDishesResponse from(
            final Restaurant restaurant
    ) {
        int draftCount = (int)restaurant.getMenu().stream()
                .filter(dish -> dish.getDraft() != null)
                .count();

        return new RestaurantDishesResponse(
                restaurant.getId().value(),
                draftCount,
                restaurant.getPublishedDishCount(),
                restaurant.getMenu().stream()
                        .map(DishDto::from)
                        .toList()
        );
    }
}
