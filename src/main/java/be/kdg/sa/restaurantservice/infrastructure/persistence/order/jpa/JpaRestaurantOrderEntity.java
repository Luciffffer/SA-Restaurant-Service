package be.kdg.sa.restaurantservice.infrastructure.persistence.order.jpa;

import be.kdg.sa.restaurantservice.domain.order.OrderId;
import be.kdg.sa.restaurantservice.domain.order.OrderStatus;
import be.kdg.sa.restaurantservice.domain.order.RestaurantOrder;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "restaurant_orders")
public class JpaRestaurantOrderEntity {

    @Id
    private UUID id;

    @Column(name = "restaurant_id", nullable = false)
    private UUID restaurantId;

    @Column(name = "placed_at", nullable = false, updatable = false)
    private Instant placedAt;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<JpaOrderLineEntity> orderLines;

    protected JpaRestaurantOrderEntity() { } // For JPA

    public JpaRestaurantOrderEntity(
            UUID id,
            UUID restaurantId,
            Instant placedAt,
            OrderStatus status
    ) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.placedAt = placedAt;
        this.status = status;
    }

    // Getters

    public UUID getId() {
        return id;
    }

    // Setters

    public void setOrderLines(List<JpaOrderLineEntity> orderLines) {
        this.orderLines = orderLines;
        orderLines.forEach(line -> line.setOrder(this));
    }

    // Mapping methods

    public static JpaRestaurantOrderEntity fromDomain(RestaurantOrder order) {
        var entity = new JpaRestaurantOrderEntity(
                order.getOrderId().value(),
                order.getRestaurantId().value(),
                order.getPlacedAt(),
                order.getStatus()
        );

        var lineEntities = order.getOrderLines().stream()
                .map(JpaOrderLineEntity::fromDomain)
                .toList();

        entity.setOrderLines(lineEntities);
        return entity;
    }

    public RestaurantOrder toDomain() {
        return new RestaurantOrder(
                new OrderId(this.id),
                new RestaurantId(this.restaurantId),
                this.orderLines.stream()
                        .map(JpaOrderLineEntity::toDomain)
                        .toList(),
                this.placedAt,
                this.status
        );
    }

}
