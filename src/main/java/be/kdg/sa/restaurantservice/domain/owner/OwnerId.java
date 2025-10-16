package be.kdg.sa.restaurantservice.domain.owner;

import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import org.springframework.util.Assert;

import java.util.UUID;

public record OwnerId(
        UUID value
) {
    public OwnerId {
        Assert.notNull(value, "OwnerId must not be null");
    }

    public static RestaurantId create() {
        return new RestaurantId(UUID.randomUUID());
    }
}