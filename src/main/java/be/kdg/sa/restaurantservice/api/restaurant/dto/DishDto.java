package be.kdg.sa.restaurantservice.api.restaurant.dto;

import be.kdg.sa.restaurantservice.domain.restaurant.dish.Dish;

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
