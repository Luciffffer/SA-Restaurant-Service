package be.kdg.sa.restaurantservice.domain.restaurant.dish;

import org.jmolecules.ddd.annotation.ValueObject;

// A value object representing a version of a dish with its details.

// Currently, data of previous dish versions is not stored. Only the draft and published versions are kept.
// However, the cool part is that if we ever want to implement version history in the future,
// we can easily do so :)))

@ValueObject
public record DishVersion(
        String name,
        String description,
        String imageUrl,
        Money price
) {
}
