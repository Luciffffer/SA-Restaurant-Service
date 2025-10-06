package be.kdg.sa.restaurantservice.infrastructure.persistence.publicationschedule.jpa;

import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationSchedule;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationScheduleId;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "publication_schedules")
public class JpaPublicationScheduleEntity {

    @Id
    private UUID id;

    @Column(name = "restaurant_id", nullable = false)
    private UUID restaurantId;

    @ElementCollection
    @CollectionTable(
            name = "publication_schedule_dishes",
            joinColumns = @JoinColumn(name = "publication_schedule_id")
    )
    @Column(name = "dish_id", nullable = false)
    private List<UUID> dishIds;

    @Column(name = "publish_at", nullable = false)
    private LocalDateTime publishAt;

    private boolean executed;

    private boolean cancelled;

    private String cancellationReason;

    protected JpaPublicationScheduleEntity() {} // For JPA

    public JpaPublicationScheduleEntity(
            UUID id,
            UUID restaurantId,
            List<UUID> dishIds,
            LocalDateTime publishAt,
            boolean executed,
            boolean cancelled,
            String cancellationReason
    ) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.dishIds = dishIds;
        this.publishAt = publishAt;
        this.executed = executed;
        this.cancelled = cancelled;
        this.cancellationReason = cancellationReason;
    }

    // Mapping methods

    public static JpaPublicationScheduleEntity fromDomain(
            PublicationSchedule schedule
    ) {
        return new JpaPublicationScheduleEntity(
                schedule.getId().value(),
                schedule.getRestaurantId().value(),
                schedule.getDishIds().stream().map(DishId::value).toList(),
                schedule.getPublishAt(),
                schedule.isExecuted(),
                schedule.isCancelled(),
                schedule.getCancellationReason()
        );
    }

    public PublicationSchedule toDomain() {
        return new PublicationSchedule(
                new PublicationScheduleId(this.id),
                new RestaurantId(this.restaurantId),
                this.dishIds.stream().map(dishId -> new DishId(dishId)).toList(),
                this.publishAt,
                this.executed,
                this.cancelled,
                this.cancellationReason
        );
    }

}
