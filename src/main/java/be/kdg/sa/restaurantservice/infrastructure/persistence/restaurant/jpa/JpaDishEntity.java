package be.kdg.sa.restaurantservice.infrastructure.persistence.restaurant.jpa;

import be.kdg.sa.restaurantservice.domain.restaurant.dish.Dish;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishVersion;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.Money;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "dishes")
public class JpaDishEntity {

    @Id
    private UUID id;

    @Column(name = "out_of_stock")
    private boolean outOfStock;

    @ManyToOne
    private JpaRestaurantEntity restaurant;

    // In more complex systems, a separate DishVersion entity/table might be used
    // Since this is a simplified example, I will just implement the fields directly here

    // Draft version fields
    @Column(name = "draft_name")
    private String draftName;

    @Column(name = "draft_description")
    private String draftDescription;

    @Column(name = "draft_image_url")
    private String draftImageUrl;

    @Column(name = "draft_price")
    private BigDecimal draftPrice;

    // Published version fields
    @Column(name = "published_name")
    private String publishedName;

    @Column(name = "published_description")
    private String publishedDescription;

    @Column(name = "published_image_url")
    private String publishedImageUrl;

    @Column(name = "published_price")
    private BigDecimal publishedPrice;

    protected JpaDishEntity() {} // For JPA

    public JpaDishEntity(
            UUID id,
            boolean outOfStock,
            String draftName,
            String draftDescription,
            String draftImageUrl,
            BigDecimal draftPrice,
            String publishedName,
            String publishedDescription,
            String publishedImageUrl,
            BigDecimal publishedPrice
    ) {
        this.id = id;
        this.outOfStock = outOfStock;
        this.draftName = draftName;
        this.draftDescription = draftDescription;
        this.draftImageUrl = draftImageUrl;
        this.draftPrice = draftPrice;
        this.publishedName = publishedName;
        this.publishedDescription = publishedDescription;
        this.publishedImageUrl = publishedImageUrl;
        this.publishedPrice = publishedPrice;
    }

    // Setters

    public void setRestaurant(JpaRestaurantEntity restaurant) {
        this.restaurant = restaurant;
    }

    // Mapping methods

    public static JpaDishEntity fromDomain(
            Dish dish
    ) {
        var draft = dish.getDraft();
        var published = dish.getPublished();

        return new JpaDishEntity(
                dish.getId().value(),
                dish.isOutOfStock(),

                draft != null ? draft.name() : null,
                draft != null ? draft.description() : null,
                draft != null ? draft.imageUrl() : null,
                draft != null ? draft.price().amount() : null,

                published != null ? published.name() : null,
                published != null ? published.description() : null,
                published != null ? published.imageUrl() : null,
                published != null ? published.price().amount() : null
        );
    }

    public Dish toDomain() {
        // Reconstruct draft and published versions
        var draft = draftName != null ? new DishVersion(
                draftName,
                draftDescription,
                draftImageUrl,
                new Money(draftPrice)
        ) : null;

        var published = publishedName != null ? new DishVersion(
                publishedName,
                publishedDescription,
                publishedImageUrl,
                new Money(publishedPrice)
        ) : null;

        return new Dish(
                new DishId(this.id),
                published,
                draft,
                outOfStock
        );
    }

}
