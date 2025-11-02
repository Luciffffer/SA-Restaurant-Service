package be.kdg.sa.restaurantservice.domain.restaurant;

// Domain Service to enforce the policy on the maximum number of published dishes

import be.kdg.sa.restaurantservice.infrastructure.config.RestaurantConfig;
import org.springframework.stereotype.Service;

@Service
public class PublishedDishPolicy {

    private final RestaurantConfig restaurantConfig;

    public PublishedDishPolicy(RestaurantConfig restaurantConfig) {
        this.restaurantConfig = restaurantConfig;
    }

    public void validatePublishLimit(long currentPublishedDishes) {
        if (currentPublishedDishes >= restaurantConfig.getMaxPublishedDishes()) {
            throw new IllegalStateException("Cannot publish more than " + restaurantConfig.getMaxPublishedDishes() + " dishes.");
        }
    }

    public void validateBulkPublishLimit(long currentPublishedDishes, long dishesToPublish) {
        if (currentPublishedDishes + dishesToPublish > restaurantConfig.getMaxPublishedDishes()) {
            throw new IllegalStateException("Cannot publish " + dishesToPublish +
                    " dishes. Would exceed maximum of " + restaurantConfig.getMaxPublishedDishes() + " dishes.");
        }
    }
}
