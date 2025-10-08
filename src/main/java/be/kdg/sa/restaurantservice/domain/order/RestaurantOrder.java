package be.kdg.sa.restaurantservice.domain.order;

import be.kdg.sa.restaurantservice.domain.order.events.OrderAcceptedEvent;
import be.kdg.sa.restaurantservice.domain.order.events.OrderDeclinedEvent;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.util.ArrayList;
import java.util.List;

@AggregateRoot
public class RestaurantOrder extends be.kdg.sa.restaurantservice.domain.AggregateRoot {

    @Identity
    private final OrderId orderId;

    private final RestaurantId restaurantId;
    private final List<OrderLine> orderLines;

    private OrderStatus status;

    public RestaurantOrder(
            final OrderId orderId,
            final RestaurantId restaurantId,
            final List<OrderLine> orderLines,
            final OrderStatus status
    ) {
        this.orderId = orderId;
        this.restaurantId = restaurantId;
        this.orderLines = new ArrayList<>(orderLines);
        this.status = status;
    }

    public static RestaurantOrder create(
            final OrderId orderId,
            final RestaurantId restaurantId,
            final List<OrderLine> orderLines
    ) {
        return new RestaurantOrder(orderId, restaurantId, orderLines, OrderStatus.PENDING);
    }

    // Getters

    public OrderId getOrderId() {
        return orderId;
    }

    public RestaurantId getRestaurantId() {
        return restaurantId;
    }

    public List<OrderLine> getOrderLines() {
        return new ArrayList<>(orderLines);
    }

    public OrderStatus getStatus() {
        return status;
    }

    // Update methods

    public void accept() {
        if (this.status != OrderStatus.PENDING) {
            throw new IllegalStateException("Only pending orders can be accepted");
        }
        this.status = OrderStatus.ACCEPTED;
        addDomainEvent(new OrderAcceptedEvent(orderId.value()));
    }

    public void decline() {
        if (this.status != OrderStatus.PENDING) {
            throw new IllegalStateException("Only pending orders can be declined");
        }
        this.status = OrderStatus.DECLINED;
        addDomainEvent(new OrderDeclinedEvent(orderId.value()));
    }

}
