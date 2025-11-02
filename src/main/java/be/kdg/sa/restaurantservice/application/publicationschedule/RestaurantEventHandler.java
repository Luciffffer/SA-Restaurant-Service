package be.kdg.sa.restaurantservice.application.publicationschedule;

import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationScheduleRepository;
import be.kdg.sa.restaurantservice.domain.restaurant.events.DishPublishedEvent;
import be.kdg.sa.restaurantservice.domain.restaurant.Restaurant;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class RestaurantEventHandler {

    private final PublicationScheduleRepository publicationSchedules;
    private final RestaurantRepository restaurants;
    private static final Logger log = LoggerFactory.getLogger(RestaurantEventHandler.class);

    public RestaurantEventHandler(
            PublicationScheduleRepository publicationSchedules,
            RestaurantRepository restaurants
    ) {
        this.publicationSchedules = publicationSchedules;
        this.restaurants = restaurants;
    }

    @EventListener
    public void handleDishPublished(DishPublishedEvent event) {
        log.debug("Processing DishPublishedEvent for restaurant {}", event.getRestaurantId());
        var restaurant = restaurants.findById(event.getRestaurantId())
                .orElseThrow(() -> {
                    log.warn("Restaurant not found: {}", event.getRestaurantId());
                    return new IllegalStateException("Restaurant not found: " + event.getRestaurantId());
                });

        var publishedCount = restaurant.getPublishedDishCount();

        var pendingSchedules = publicationSchedules
                .findPendingSchedulesByRestaurantId(event.getRestaurantId());

        for (var schedule : pendingSchedules) {
            if (publishedCount + schedule.getDishIds().size() > Restaurant.MAX_PUBLISHED_DISHES) {
                schedule.cancel("Cannot publish dishes, would exceed max limit");
                log.info("Cancelled publication schedule {} for restaurant {} due to max dish limit",
                        schedule.getId(), event.getRestaurantId());
                publicationSchedules.save(schedule);
            }
        }
        log.info("Processed DishPublishedEvent for restaurant {}: evaluated {} pending schedules",
                event.getRestaurantId(), pendingSchedules.size());
    }
}
