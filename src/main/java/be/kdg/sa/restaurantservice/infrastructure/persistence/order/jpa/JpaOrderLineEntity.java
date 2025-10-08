package be.kdg.sa.restaurantservice.infrastructure.persistence.order.jpa;

import be.kdg.sa.restaurantservice.domain.order.OrderLine;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "order_lines")
public class JpaOrderLineEntity {

    // Surrogate key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dish_id", nullable = false)
    private UUID dishId;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @ManyToOne
    private JpaRestaurantOrderEntity order;

    protected JpaOrderLineEntity() { } // For JPA

    public JpaOrderLineEntity(UUID dishId, int quantity) {
        this.dishId = dishId;
        this.quantity = quantity;
    }

    // Setters

    public void setOrder(JpaRestaurantOrderEntity order) {
        this.order = order;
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
                new DishId(dishId),
                quantity
        );
    }

}
