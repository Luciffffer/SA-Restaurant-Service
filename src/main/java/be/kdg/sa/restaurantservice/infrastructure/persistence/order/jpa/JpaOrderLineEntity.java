package be.kdg.sa.restaurantservice.infrastructure.persistence.order.jpa;

import be.kdg.sa.restaurantservice.domain.order.OrderLine;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "order_lines")
public class JpaOrderLineEntity {

    @EmbeddedId
    private JpaOrderLineId id;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @ManyToOne
    @MapsId("orderId")
    private JpaRestaurantOrderEntity order;

    protected JpaOrderLineEntity() { } // For JPA

    public JpaOrderLineEntity(UUID dishId, int quantity) {
        this.id = new JpaOrderLineId(dishId);
        this.quantity = quantity;
    }

    // Setters

    public void setOrder(JpaRestaurantOrderEntity order) {
        this.order = order;
        this.id.setOrderId(order.getId());
    }

    // Mapping methods

    public static JpaOrderLineEntity fromDomain(OrderLine line) {
        return new JpaOrderLineEntity(
                line.dishId().value(),
                line.quantity()
        );
    }

    public OrderLine toDomain() {
        return new OrderLine(
                new DishId(id.getDishId()),
                quantity
        );
    }

}
