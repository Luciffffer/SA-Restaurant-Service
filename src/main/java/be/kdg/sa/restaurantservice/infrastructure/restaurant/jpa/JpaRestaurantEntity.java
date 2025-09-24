package be.kdg.sa.restaurantservice.infrastructure.restaurant.jpa;

import be.kdg.sa.restaurantservice.domain.restaurant.Restaurant;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import jakarta.persistence.*;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "restaurants")
public class JpaRestaurantEntity {

    @Id
    private UUID id;

    @Embedded
    private JpaRestaurantInfoEmbeddable info;

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<JpaTimeSlotEntity> timeSlots;

    protected JpaRestaurantEntity() {} // For JPA

    public JpaRestaurantEntity(
            UUID id,
            JpaRestaurantInfoEmbeddable info
    ) {
        this.id = id;
        this.info = info;
    }

    // Getters

    public UUID getId() {
        return id;
    }

    // Setters

    public void setTimeSlots(List<JpaTimeSlotEntity> timeSlots) {
        this.timeSlots = timeSlots;
        timeSlots.forEach(timeSlot -> timeSlot.setRestaurant(this));
    }

    // Mapping methods

    public static JpaRestaurantEntity fromDomain(Restaurant restaurant) {
        var info = JpaRestaurantInfoEmbeddable.fromDomain(restaurant.getInfo());

        var entity = new JpaRestaurantEntity(
                restaurant.getId().value(),
                info
        );

        var timeSlots = JpaTimeSlotEntity.fromDomain(
                restaurant.getWeeklySchedule(), restaurant.getId().value());

        entity.setTimeSlots(timeSlots);
        return entity;
    }

    public Restaurant toDomain() {
        var restaurant = new Restaurant(
                new RestaurantId(this.id),
                this.info.toDomain(),
                JpaTimeSlotEntity.toDomain(this.timeSlots)
        );

        return restaurant;
    }

}
