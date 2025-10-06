package be.kdg.sa.restaurantservice.domain.restaurant.dish.pricecategorystrategy;

import be.kdg.sa.restaurantservice.domain.restaurant.dish.PriceCategory;
import be.kdg.sa.restaurantservice.domain.restaurant.Restaurant;

public interface PriceCategoryStrategy {
    PriceCategory calculate(Restaurant restaurant);
}
