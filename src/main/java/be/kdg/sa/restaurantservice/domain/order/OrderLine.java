package be.kdg.sa.restaurantservice.domain.order;

import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record OrderLine(
        DishId dishId,
        int quantity
) {
    public OrderLine {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
    }
}
