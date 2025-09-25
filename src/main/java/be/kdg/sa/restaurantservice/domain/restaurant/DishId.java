package be.kdg.sa.restaurantservice.domain.restaurant;

import org.springframework.util.Assert;

import java.util.UUID;

public record DishId(
        UUID value
) {
    public DishId {
        Assert.notNull(value, "DishId must not be null");
    }

    public static DishId create() {
        return new DishId(UUID.randomUUID());
    }
}
