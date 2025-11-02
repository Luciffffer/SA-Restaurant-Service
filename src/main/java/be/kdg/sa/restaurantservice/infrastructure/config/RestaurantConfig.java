package be.kdg.sa.restaurantservice.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "restaurant")
public class RestaurantConfig {
    private int maxPublishedDishes = 10;

    public int getMaxPublishedDishes() {
        return maxPublishedDishes;
    }

    public void setMaxPublishedDishes(int maxPublishedDishes) {
        this.maxPublishedDishes = maxPublishedDishes;
    }
}
