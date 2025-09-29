package be.kdg.sa.restaurantservice.api.restaurant.dto;

import be.kdg.sa.restaurantservice.domain.restaurant.Dish;

import java.time.LocalDateTime;
import java.util.UUID;

public record DishDto(
        UUID id,
        DishVersionDto draft,
        DishVersionDto published,
        boolean outOfStock
) {
    public static DishDto from(
            final Dish dish
    ) {
        return new DishDto(
                dish.getId().value(),
                dish.getDraft() != null ? DishVersionDto.from(dish.getDraft()) : null,
                dish.getPublished() != null ? DishVersionDto.from(dish.getPublished()) : null,
                dish.isOutOfStock()
        );
    }
}
