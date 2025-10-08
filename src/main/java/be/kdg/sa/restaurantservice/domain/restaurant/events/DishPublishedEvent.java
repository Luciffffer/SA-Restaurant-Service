package be.kdg.sa.restaurantservice.domain.restaurant.events;

import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import org.jmolecules.event.annotation.DomainEvent;

@DomainEvent
public class DishPublishedEvent extends be.kdg.sa.restaurantservice.domain.DomainEvent {
    private final RestaurantId restaurantId;
    private final DishId dishId;

    public DishPublishedEvent(
            RestaurantId restaurantId,
            DishId dishId
    ) {
        super();
        this.restaurantId = restaurantId;
        this.dishId = dishId;
    }

    public RestaurantId getRestaurantId() {
        return restaurantId;
    }

    public DishId getDishId() {
        return dishId;
    }
}
