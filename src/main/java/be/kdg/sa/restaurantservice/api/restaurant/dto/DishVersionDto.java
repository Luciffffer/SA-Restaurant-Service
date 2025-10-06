package be.kdg.sa.restaurantservice.api.restaurant.dto;

import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishVersion;

import java.math.BigDecimal;

public record DishVersionDto(
        String name,
        String description,
        String imageUrl,
        BigDecimal price
) {
    public static DishVersionDto from(
            final DishVersion dishVersion
    ) {
        return new DishVersionDto(
                dishVersion.name(),
                dishVersion.description(),
                dishVersion.imageUrl(),
                dishVersion.price().amount()
        );
    }
}
