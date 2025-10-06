package be.kdg.sa.restaurantservice.domain.restaurant.dish.pricecategorystrategy;

import be.kdg.sa.restaurantservice.domain.restaurant.dish.Dish;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.Money;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.PriceCategory;
import be.kdg.sa.restaurantservice.domain.restaurant.Restaurant;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class AverageMenuPriceCategoryStrategy implements  PriceCategoryStrategy {

    @Override
    public PriceCategory calculate(Restaurant restaurant) {
        var publishedDishes = restaurant.getPublishedDishes();

        if (publishedDishes.isEmpty()) {
            return PriceCategory.MID_RANGE; // Default
        }

        var averagePrice = publishedDishes.stream()
                .map(Dish::getPrice)
                .reduce(Money.ZERO, Money::add)
                .amount()
                .divide(BigDecimal.valueOf(publishedDishes.size()), RoundingMode.HALF_UP);

        if (averagePrice.compareTo(BigDecimal.TEN) <= 0) {
            return PriceCategory.BUDGET;
        } else if (averagePrice.compareTo(BigDecimal.valueOf(30)) <= 0) {
            return PriceCategory.MID_RANGE;
        } else if (averagePrice.compareTo(BigDecimal.valueOf(60)) <= 0) {
            return PriceCategory.HIGH_END;
        } else {
            return PriceCategory.PREMIUM;
        }
    }

}
