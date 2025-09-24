package be.kdg.sa.restaurantservice.domain.restaurant;

import org.springframework.util.Assert;

import java.util.UUID;

public record RestaurantId(
        UUID value
) {
    public RestaurantId {
        Assert.notNull(value, "RestaurantId must not be null");
    }

    public static RestaurantId create() {
        return new RestaurantId(UUID.randomUUID());
    }
}
