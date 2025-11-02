package be.kdg.sa.restaurantservice.domain.publicationschedule;

import be.kdg.sa.restaurantservice.domain.restaurant.PublishedDishPolicy;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import be.kdg.sa.restaurantservice.domain.restaurant.Restaurant;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PublicationScheduleDomainService {

    private final PublishedDishPolicy publishedDishPolicy;

    public PublicationScheduleDomainService(PublishedDishPolicy publishedDishPolicy) {
        this.publishedDishPolicy = publishedDishPolicy;
    }

    public List<PublicationSchedule> prepareScheduleUpdates(
            List<DishId> dishIds,
            List<PublicationSchedule> existingSchedules) {

        return existingSchedules.stream()
                .filter(schedule -> schedule.containsAnyDish(dishIds))
                .peek(schedule -> dishIds.forEach(schedule::removeDish))
                .toList();
    }

    public void validateDishLimit(
            Restaurant restaurant,
            List<DishId> dishIds,
            List<PublicationSchedule> schedules
    ) {
        var currentPublished = restaurant.getPublishedDishCount();

        var dishesBeingReplaced = schedules.stream()
                .flatMap(schedule -> schedule.getDishIds().stream())
                .filter(dishIds::contains)
                .distinct()
                .count();

        var newDishCount = dishIds.size() - dishesBeingReplaced;

        var remainingScheduledCount = schedules.stream()
                .mapToLong(schedule -> schedule.getDishIds().stream()
                        .filter(id -> !dishIds.contains(id))
                        .count())
                .sum();

        try {
            publishedDishPolicy.validateBulkPublishLimit(
                currentPublished,
                remainingScheduledCount + newDishCount
            );
        } catch (IllegalStateException e) {
            throw new IllegalStateException("Cannot schedule dishes, would exceed max published dishes", e);
        }
    }

    public void validateDishesSchedulable(Restaurant restaurant, List<DishId> dishIds) {
        for (var dishId : dishIds) {
            var dish = restaurant.findDishById(dishId);
            if (!dish.isSchedulable()) {
                throw new IllegalStateException("Dish " + dishId + " is not schedulable");
            }
        }
    }

}
