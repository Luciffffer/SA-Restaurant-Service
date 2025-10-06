package be.kdg.sa.restaurantservice.domain.restaurant;

import be.kdg.sa.restaurantservice.domain.restaurant.dish.PriceCategory;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.pricecategorystrategy.PriceCategoryStrategy;
import org.springframework.stereotype.Service;

@Service
public class PriceCategoryDomainService {

    private final PriceCategoryStrategy priceCategoryStrategy;

    public PriceCategoryDomainService(PriceCategoryStrategy priceCategoryStrategy) {
        this.priceCategoryStrategy = priceCategoryStrategy;
    }

    public PriceCategory calculateFor(Restaurant restaurant) {
        return priceCategoryStrategy.calculate(restaurant);
    }

}
