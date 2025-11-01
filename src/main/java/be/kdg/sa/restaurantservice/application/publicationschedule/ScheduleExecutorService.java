package be.kdg.sa.restaurantservice.application.publicationschedule;

import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationSchedule;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationScheduleRepository;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScheduleExecutorService {

    private final RestaurantRepository restaurants;
    private final PublicationScheduleRepository publicationSchedules;
    private static final Logger log = LoggerFactory.getLogger(ScheduleExecutorService.class);


    public ScheduleExecutorService(
            RestaurantRepository restaurants,
            PublicationScheduleRepository publicationSchedules
    ) {
        this.restaurants = restaurants;
        this.publicationSchedules = publicationSchedules;
    }

    @Transactional
    public void executeSchedule(PublicationSchedule schedule) {
        log.debug("Executing schedule {} for restaurant {}", schedule.getId(), schedule.getRestaurantId());
        var restaurant = restaurants.findById(schedule.getRestaurantId())
                .orElseThrow(() -> {
                    log.error("Restaurant with id {} not found", schedule.getRestaurantId());
                    return new IllegalStateException("Restaurant with id " + schedule.getRestaurantId().value() + " not found");
                });


        try {
            restaurant.publishDishes(schedule.getDishIds());
            schedule.markAsExecuted();
            log.info("Successfully executed publication schedule {} for restaurant {}", schedule.getId(), schedule.getRestaurantId());
        } catch (IllegalStateException e) {
            schedule.cancel(e.getMessage());
            log.warn("Failed to execute publication schedule {} for restaurant {}: {}", schedule.getId(), schedule.getRestaurantId(), e.getMessage());
        }

        restaurants.save(restaurant);
        publicationSchedules.save(schedule);
        log.info("Saved changes for publication schedule {} and restaurant {}", schedule.getId(), schedule.getRestaurantId());
    }
}
