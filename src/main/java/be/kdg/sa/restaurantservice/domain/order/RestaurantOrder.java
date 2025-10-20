package be.kdg.sa.restaurantservice.domain.order;

import be.kdg.sa.restaurantservice.domain.order.events.OrderAcceptedEvent;
import be.kdg.sa.restaurantservice.domain.order.events.OrderPreparingEvent;
import be.kdg.sa.restaurantservice.domain.order.events.OrderReadyForPickupEvent;
import be.kdg.sa.restaurantservice.domain.order.events.OrderRejectedEvent;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@AggregateRoot
public class RestaurantOrder extends be.kdg.sa.restaurantservice.domain.AggregateRoot {

    @Identity
    private final OrderId orderId;

    private final RestaurantId restaurantId;
    private final List<OrderLine> orderLines;
    private final Instant placedAt;

    private OrderStatus status;

    public RestaurantOrder(
            final OrderId orderId,
            final RestaurantId restaurantId,
            final List<OrderLine> orderLines,
            final Instant placedAt,
            final OrderStatus status
    ) {
        this.orderId = orderId;
        this.restaurantId = restaurantId;
        this.orderLines = new ArrayList<>(orderLines);
        this.placedAt = placedAt;
        this.status = status;
    }

    public static RestaurantOrder create(
            final OrderId orderId,
            final RestaurantId restaurantId,
            final Instant placedAt,
            final List<OrderLine> orderLines
    ) {
        return new RestaurantOrder(orderId, restaurantId, orderLines, placedAt, OrderStatus.PENDING);
    }

    // Getters

    public OrderId getOrderId() {
        return orderId;
    }

    public RestaurantId getRestaurantId() {
        return restaurantId;
    }

    public Instant getPlacedAt() {
        return placedAt;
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
        addDomainEvent(new OrderAcceptedEvent(orderId.value(), restaurantId.value()));
    }

    public void reject(String reason) {
        if (this.status != OrderStatus.PENDING) {
            throw new IllegalStateException("Only pending orders can be declined");
        }
        addDomainEvent(new OrderRejectedEvent(orderId.value(), reason));
    }

    public void markPreparing() {
        if (this.status != OrderStatus.ACCEPTED) {
            throw new IllegalStateException("Only accepted orders can be marked as preparing");
        }
        this.status = OrderStatus.PREPARING;
        addDomainEvent(new OrderPreparingEvent(orderId.value()));
    }

    public void markReadyForPickup() {
        if (this.status != OrderStatus.PREPARING) {
            throw new IllegalStateException("Only orders that are being prepared can be marked as ready for pickup");
        }
        this.status = OrderStatus.READY_FOR_PICKUP;
        addDomainEvent(new OrderReadyForPickupEvent(orderId.value()));
    }

}
