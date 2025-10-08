package be.kdg.sa.restaurantservice.infrastructure.persistence.order.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;
import java.util.UUID;

@Embeddable
public class JpaOrderLineId {
    @Column(name = "order_id", nullable = false)
    private UUID orderId;

    @Column(name = "dish_id", nullable = false)
    private UUID dishId;

    public JpaOrderLineId() { } // For JPA

    public JpaOrderLineId(UUID dishId) {
        this.dishId = dishId;
    }

    // Getters

    public UUID getOrderId() {
        return orderId;
    }

    public UUID getDishId() {
        return dishId;
    }

    // Setters

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    // equals and hashCode

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof JpaOrderLineId that)) return false;
        return orderId.equals(that.orderId) && dishId.equals(that.dishId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, dishId);
    }
}
