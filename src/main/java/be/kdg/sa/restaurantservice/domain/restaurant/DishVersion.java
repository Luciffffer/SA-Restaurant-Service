package be.kdg.sa.restaurantservice.domain.restaurant;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record DishVersion(
        String name,
        String description,
        String imageUrl,
        Money price
) {
}
