package be.kdg.sa.restaurantservice.domain.publicationschedule;

import be.kdg.sa.restaurantservice.domain.restaurant.PublishedDishPolicy;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@AggregateRoot
public class PublicationSchedule extends be.kdg.sa.restaurantservice.domain.AggregateRoot {

    @Identity
    private final PublicationScheduleId id;

    private final RestaurantId restaurantId;
    private final List<DishId> dishIds;
    private final LocalDateTime publishAt;
    private boolean executed;
    private boolean cancelled;
    private String cancellationReason;

    public PublicationSchedule(
            PublicationScheduleId id,
            RestaurantId restaurantId,
            List<DishId> dishIds,
            LocalDateTime publishAt
    ) {
        this(id, restaurantId, dishIds, publishAt, false, false, null);
    }

    public PublicationSchedule(
            PublicationScheduleId id,
            RestaurantId restaurantId,
            List<DishId> dishIds,
            LocalDateTime publishAt,
            boolean executed,
            boolean cancelled,
            String cancellationReason
    ) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.dishIds = new ArrayList<>(dishIds);
        this.publishAt = publishAt;
        this.executed = executed;
        this.cancelled = cancelled;
        this.cancellationReason = cancellationReason;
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

    public void cancel(String reason) {
        this.cancelled = true;
        this.cancellationReason = reason;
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

    public boolean isCancelled() {
        return cancelled;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public boolean containsAnyDish(List<DishId> dishIds) {
        return this.dishIds.stream().anyMatch(dishIds::contains);
    }

    // Pass domain service. From what I understand, this is recommended for complex business logic
    // that doesn't fit neatly within one aggregate.
    public void validateAgainstPublishedCount(long currentPublishedCount, PublishedDishPolicy policy) {
        if (this.cancelled || this.executed) {
            return;
        }

        try {
            policy.validateBulkPublishLimit(currentPublishedCount, this.dishIds.size());
        } catch (IllegalStateException e) {
            this.cancel("Publication schedule invalidated: would exceed published dish limit.");
        }
    }
}
