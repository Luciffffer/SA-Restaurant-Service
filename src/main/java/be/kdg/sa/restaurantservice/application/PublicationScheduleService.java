package be.kdg.sa.restaurantservice.application;

import be.kdg.sa.restaurantservice.api.publicationservice.dto.PublicationScheduleDto;
import be.kdg.sa.restaurantservice.domain.exceptions.NotFoundException;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationSchedule;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationScheduleId;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationScheduleRepository;
import be.kdg.sa.restaurantservice.domain.restaurant.DishId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class PublicationScheduleService {

    private final PublicationScheduleRepository publicationSchedules;
    private final RestaurantRepository restaurants;

    public PublicationScheduleService(
            PublicationScheduleRepository publicationSchedules,
            RestaurantRepository restaurants
    ) {
        this.publicationSchedules = publicationSchedules;
        this.restaurants = restaurants;
    }

    // ADD

    public PublicationSchedule add(
        RestaurantId restaurantId,
        PublicationScheduleDto publicationScheduleDto
    ) {
        // Quite a lot of orchestration. Maybe move to a domain service later on?

        var restaurant = restaurants.findById(restaurantId)
                .orElseThrow(() -> new NotFoundException("Restaurant with id " + restaurantId.value() + " not found"));

        // Rule 1: validate dishes
        for (UUID dishId : publicationScheduleDto.dishIds()) {
            var dish = restaurant.findDishById(new DishId(dishId));
            if (!dish.isSchedulable()) {
                throw new IllegalStateException("Dish " + dishId + " is not schedulable (draft missing)");
            }
        }

        // Rule 2: ensure dish is not already in another schedule
        for (UUID dishId : publicationScheduleDto.dishIds()) {
            var existing = publicationSchedules.findActiveScheduleByDishId(new DishId(dishId));
            if (existing.isPresent()) {
                var oldSchedule = existing.get();
                oldSchedule.removeDish(new DishId(dishId));
                if (oldSchedule.isEmpty()) {
                    publicationSchedules.delete(oldSchedule); // Rule 3: delete empty schedules
                } else {
                    publicationSchedules.save(oldSchedule);
                }
            }
        }

        // Create and save new schedule
        var newSchedule = new PublicationSchedule(
                PublicationScheduleId.create(),
                restaurantId,
                publicationScheduleDto.dishIds().stream().map(DishId::new).toList(),
                publicationScheduleDto.publishAt()
        );
        publicationSchedules.save(newSchedule);

        return newSchedule;
    }

}
