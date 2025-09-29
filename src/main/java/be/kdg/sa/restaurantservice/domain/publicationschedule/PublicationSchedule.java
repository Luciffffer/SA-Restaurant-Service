package be.kdg.sa.restaurantservice.domain.publicationschedule;

import be.kdg.sa.restaurantservice.domain.restaurant.DishId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@AggregateRoot
public class PublicationSchedule {

    @Identity
    private final PublicationScheduleId id;

    private final RestaurantId restaurantId;
    private final List<DishId> dishIds;
    private final LocalDateTime publishAt;
    private boolean executed;

    public PublicationSchedule(
            PublicationScheduleId id,
            RestaurantId restaurantId,
            List<DishId> dishIds,
            LocalDateTime publishAt
    ) {
        this(id, restaurantId, dishIds, publishAt, false);
    }

    public PublicationSchedule(
            PublicationScheduleId id,
            RestaurantId restaurantId,
            List<DishId> dishIds,
            LocalDateTime publishAt,
            boolean executed
    ) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.dishIds = new ArrayList<>(dishIds);
        this.publishAt = publishAt;
        this.executed = executed;
    }

    // Setters

    public void markAsExecuted() {
        this.executed = true;
    }

    public void removeDish(DishId dishId) {
        this.dishIds.remove(dishId);
    }

    public void addDish(DishId dishId) {
        if (!this.dishIds.contains(dishId)) {
            this.dishIds.add(dishId);
        }
    }

    // Getters

    public boolean isDue(LocalDateTime now) {
        return !executed && (publishAt.isBefore(now) || publishAt.isEqual(now));
    }

    public PublicationScheduleId getId() {
        return id;
    }

    public RestaurantId getRestaurantId() {
        return restaurantId;
    }

    public List<DishId> getDishIds() {
        return dishIds;
    }

    public boolean isExecuted() {
        return executed;
    }

    public LocalDateTime getPublishAt() {
        return publishAt;
    }

    public boolean isEmpty() {
        return this.dishIds.isEmpty();
    }
}
