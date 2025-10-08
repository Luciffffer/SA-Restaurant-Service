package be.kdg.sa.restaurantservice.application.publicationschedule;

import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationScheduleRepository;
import be.kdg.sa.restaurantservice.domain.restaurant.events.DishPublishedEvent;
import be.kdg.sa.restaurantservice.domain.restaurant.Restaurant;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class RestaurantEventHandler {

    private final PublicationScheduleRepository publicationSchedules;
    private final RestaurantRepository restaurants;

    public RestaurantEventHandler(
            PublicationScheduleRepository publicationSchedules,
            RestaurantRepository restaurants
    ) {
        this.publicationSchedules = publicationSchedules;
        this.restaurants = restaurants;
    }

    @EventListener
    public void handleDishPublished(DishPublishedEvent event) {
        var restaurant = restaurants.findById(event.getRestaurantId())
                .orElseThrow(() -> new IllegalStateException("Restaurant not found: " + event.getRestaurantId()));
        var publishedCount = restaurant.getPublishedDishCount();

        var pendingSchedules = publicationSchedules
                .findPendingSchedulesByRestaurantId(event.getRestaurantId());

        for (var schedule : pendingSchedules) {
            if (publishedCount + schedule.getDishIds().size() > Restaurant.MAX_PUBLISHED_DISHES) {
                schedule.cancel("Cannot publish dishes, would exceed max limit");
                publicationSchedules.save(schedule);
            }
        }
    }

}
