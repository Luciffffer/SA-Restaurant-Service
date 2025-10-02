package be.kdg.sa.restaurantservice.application;

import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationSchedule;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationScheduleRepository;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScheduleExecutorService {

    private final RestaurantRepository restaurants;
    private final PublicationScheduleRepository publicationSchedules;

    public ScheduleExecutorService(
            RestaurantRepository restaurants,
            PublicationScheduleRepository publicationSchedules
    ) {
        this.restaurants = restaurants;
        this.publicationSchedules = publicationSchedules;
    }

    @Transactional
    public void executeSchedule(PublicationSchedule schedule) {
        var restaurant = restaurants.findById(schedule.getRestaurantId())
                .orElseThrow(() -> new IllegalStateException("Restaurant with id " + schedule.getRestaurantId().value() + " not found"));

        try {
            restaurant.publishDishes(schedule.getDishIds());
            schedule.markAsExecuted();
        } catch (IllegalStateException e) {
            schedule.cancel(e.getMessage());
        }

        restaurants.save(restaurant);
        publicationSchedules.save(schedule);
    }

}
