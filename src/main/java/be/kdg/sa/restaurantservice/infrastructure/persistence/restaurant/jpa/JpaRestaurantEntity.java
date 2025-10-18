package be.kdg.sa.restaurantservice.infrastructure.persistence.restaurant.jpa;

import be.kdg.sa.restaurantservice.domain.owner.OwnerId;
import be.kdg.sa.restaurantservice.domain.restaurant.ManualOperationState;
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

    @Column(name = "owner_id")
    private UUID ownerId;

    @Column(name = "manual_operation_state", nullable = false)
    @Enumerated(EnumType.STRING)
    private ManualOperationState manualOperationState;

    @Embedded
    private JpaRestaurantInfoEmbeddable info;

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<JpaTimeSlotEntity> timeSlots;

    @OneToMany(mappedBy = "restaurant", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<JpaDishEntity> dishes;

    protected JpaRestaurantEntity() {
    } // For JPA

    public JpaRestaurantEntity(
            UUID id,
            UUID ownerId,
            JpaRestaurantInfoEmbeddable info,
            ManualOperationState manualOperationState
    ) {
        this.id = id;
        this.ownerId = ownerId;
        this.info = info;
        this.manualOperationState = manualOperationState;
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

    public void setDishes(List<JpaDishEntity> dishes) {
        this.dishes = dishes;
        dishes.forEach(dish -> dish.setRestaurant(this));
    }

    // Mapping methods

    public static JpaRestaurantEntity fromDomain(Restaurant restaurant) {
        var info = JpaRestaurantInfoEmbeddable.fromDomain(restaurant.getInfo());

        var entity = new JpaRestaurantEntity(
                restaurant.getId().value(),
                restaurant.getOwnerId().value(),
                info,
                restaurant.getManualOperationState()
        );

        var timeSlots = JpaTimeSlotEntity.fromDomain(
                restaurant.getWeeklySchedule(), restaurant.getId().value());

        var dishes = restaurant.getMenu().stream()
                .map(JpaDishEntity::fromDomain)
                .toList();

        entity.setTimeSlots(timeSlots);
        entity.setDishes(dishes);
        return entity;
    }

    public Restaurant toDomain() {
        return new Restaurant(
                new RestaurantId(this.id),
                new OwnerId(this.ownerId),
                this.info.toDomain(),
                JpaTimeSlotEntity.toDomain(this.timeSlots),
                this.dishes.stream()
                        .map(JpaDishEntity::toDomain)
                        .toList(),
                this.manualOperationState
        );
    }

}
