package be.kdg.sa.restaurantservice.domain.restaurant;

import be.kdg.sa.restaurantservice.domain.EntityRepository;
import be.kdg.sa.restaurantservice.domain.owner.OwnerId;

public interface RestaurantRepository extends EntityRepository<Restaurant, RestaurantId> {
    boolean isOwnerOfRestaurant(OwnerId ownerId, RestaurantId restaurantId);
    boolean existsByOwnerId(OwnerId ownerId);
}
