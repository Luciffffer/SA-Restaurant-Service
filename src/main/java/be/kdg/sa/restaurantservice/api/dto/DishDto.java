package be.kdg.sa.restaurantservice.api.dto;

import be.kdg.sa.restaurantservice.domain.restaurant.Dish;
import be.kdg.sa.restaurantservice.domain.restaurant.DishStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record DishDto(
        UUID id,
        DishStatus status,
        DishVersionDto draft,
        DishVersionDto published,
        LocalDateTime scheduledPublishTime
) {
    public static DishDto from(
            final Dish dish
    ) {
        return new DishDto(
                dish.getId().value(),
                dish.getStatus(),
                dish.getDraft() != null ? DishVersionDto.from(dish.getDraft()) : null,
                dish.getPublished() != null ? DishVersionDto.from(dish.getPublished()) : null,
                dish.getScheduledPublishTime()
        );
    }
}
