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

    private boolean outOfStock;

    public Dish(
            final DishId id,
            final DishVersion published,
            final DishVersion draft,
            final boolean outOfStock
    ) {
        this.id = id;
        this.published = published;
        this.draft = draft;
        this.outOfStock = outOfStock;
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
                false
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

    public boolean isOutOfStock() {
        return outOfStock;
    }

    public boolean isSchedulable() {
        return this.draft != null;
    }

    public boolean isPublished() {
        return this.published != null;
    }

    public Money getPrice() {
        if (this.published == null) {
            return null;
        }
        return this.published.price();
    }

    // Setters / Updaters

    public void publish() {
        if (this.draft == null) {
            return;
        }
        this.published = this.draft;
        this.draft = null;
    }

    public void unpublish() {
        if (this.draft == null) {
            this.draft = this.published;
        }
        this.published = null;
    }

    public void reviseDraft(
            final String name,
            final String description,
            final String imageUrl,
            final Money price
    ) {
        this.draft = new DishVersion(name, description, imageUrl, price);
    }

    public void markOutOfStock(
            final boolean outOfStock
    ) {
        this.outOfStock = outOfStock;
    }

}
