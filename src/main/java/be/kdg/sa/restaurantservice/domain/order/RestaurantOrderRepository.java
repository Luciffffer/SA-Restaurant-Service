package be.kdg.sa.restaurantservice.domain.order;

import be.kdg.sa.restaurantservice.domain.EntityRepository;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;

import java.util.List;

public interface RestaurantOrderRepository extends EntityRepository<RestaurantOrder, OrderId> {
    List<RestaurantOrder> findByRestaurantId(RestaurantId restaurantId);
}
