package be.kdg.sa.restaurantservice.domain.restaurant.dish;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record DishId(
        UUID value
) {
    public DishId {
        Assert.notNull(value, "DishId must not be null");
    }

    public static DishId create() {
        return new DishId(UUID.randomUUID());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        DishId dishId = (DishId) o;

        return value.equals(dishId.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }
}
