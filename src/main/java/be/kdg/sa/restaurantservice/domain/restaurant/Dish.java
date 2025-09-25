package be.kdg.sa.restaurantservice.domain.restaurant;

import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

import java.time.LocalDateTime;

@Entity
public class Dish {

    @Identity
    private final DishId id;

    private DishVersion published;
    private DishVersion draft;

    private DishStatus status;
    private LocalDateTime scheduledPublishTime;

    public Dish(
            final DishId id,
            final DishVersion published,
            final DishVersion draft,
            final DishStatus status,
            final LocalDateTime scheduledPublishTime
    ) {
        this.id = id;
        this.published = published;
        this.draft = draft;
        this.status = status;
        this.scheduledPublishTime = scheduledPublishTime;
    }

    public static Dish create(
            final DishId id,
            final String name,
            final String description,
            final String imageUrl,
            final Money price
    ) {
        return new Dish(
                id,
                null,
                new DishVersion(name, description, imageUrl, price),
                DishStatus.UNPUBLISHED,
                null
        );
    }

    // Getters

    public DishId getId() {
        return id;
    }

    public DishVersion getPublished() {
        return published;
    }

    public DishVersion getDraft() {
        return draft;
    }

    public DishStatus getStatus() {
        return status;
    }

    public LocalDateTime getScheduledPublishTime() {
        return scheduledPublishTime;
    }

}
