package be.kdg.sa.restaurantservice.domain.restaurant.pricecategorystrategy;

import be.kdg.sa.restaurantservice.domain.restaurant.PriceCategory;
import be.kdg.sa.restaurantservice.domain.restaurant.Restaurant;

public interface PriceCategoryStrategy {
    PriceCategory calculate(Restaurant restaurant);
}
