package be.kdg.sa.restaurantservice.application.order;

import be.kdg.sa.restaurantservice.domain.exceptions.UnauthorizedException;
import be.kdg.sa.restaurantservice.application.restaurant.RestaurantService;
import be.kdg.sa.restaurantservice.domain.DomainEventPublisher;
import be.kdg.sa.restaurantservice.domain.exceptions.NotFoundException;
import be.kdg.sa.restaurantservice.domain.order.OrderId;
import be.kdg.sa.restaurantservice.domain.order.RestaurantOrder;
import be.kdg.sa.restaurantservice.domain.order.RestaurantOrderRepository;
import be.kdg.sa.restaurantservice.domain.owner.OwnerId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RestaurantOrderService {

    private final RestaurantOrderRepository restaurantOrders;
    private final DomainEventPublisher domainEventPublisher;
    private final RestaurantService restaurantService;

    public RestaurantOrderService(
            RestaurantOrderRepository restaurantOrders,
            DomainEventPublisher domainEventPublisher, RestaurantService restaurantService
    ) {
        this.restaurantOrders = restaurantOrders;
        this.domainEventPublisher = domainEventPublisher;
        this.restaurantService = restaurantService;
    }

    public List<RestaurantOrder> getOrdersByRestaurantIdAndOwnerId(RestaurantId restaurantId, OwnerId ownerId) {
        verifyOwnership(restaurantId, ownerId);
        return restaurantOrders.findByRestaurantId(restaurantId);
    }

    private RestaurantOrder getOrderByIdAndRestaurantIdAndOwnerId(OrderId orderId, RestaurantId restaurantId, OwnerId ownerId) {
        verifyOwnership(restaurantId, ownerId);
        var order = restaurantOrders.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        if (!order.getRestaurantId().equals(restaurantId)) {
            throw new NotFoundException("Restaurant not found");
        }

        return order;
    }

    public RestaurantOrder acceptOrder(OrderId orderId, RestaurantId restaurantId, OwnerId ownerId) {
        verifyOwnership(restaurantId, ownerId);
        var order = getOrderByIdAndRestaurantIdAndOwnerId(orderId, restaurantId, ownerId);
        order.accept();
        domainEventPublisher.publishEvents(order);
        restaurantOrders.save(order);
        return order;
    }

    public void rejectOrder(OrderId orderId, RestaurantId restaurantId, OwnerId ownerId, String reason) {
        verifyOwnership(restaurantId, ownerId);
        var order = getOrderByIdAndRestaurantIdAndOwnerId(orderId, restaurantId, ownerId);
        order.reject(reason);
        domainEventPublisher.publishEvents(order);
        restaurantOrders.delete(order);
    }

    public RestaurantOrder markOrderAsPreparing(OrderId orderId, RestaurantId restaurantId, OwnerId ownerId) {
        verifyOwnership(restaurantId, ownerId);
        var order = getOrderByIdAndRestaurantIdAndOwnerId(orderId, restaurantId, ownerId);
        order.markPreparing();
        domainEventPublisher.publishEvents(order);
        restaurantOrders.save(order);
        return order;
    }

    public RestaurantOrder markOrderAsReadyForPickup(OrderId orderId, RestaurantId restaurantId, OwnerId ownerId) {
        verifyOwnership(restaurantId, ownerId);
        var order = getOrderByIdAndRestaurantIdAndOwnerId(orderId, restaurantId, ownerId);
        order.markReadyForPickup();
        domainEventPublisher.publishEvents(order);
        restaurantOrders.save(order);
        return order;
    }

    private void verifyOwnership(RestaurantId restaurantId, OwnerId ownerId) {
        if (!restaurantService.isOwnerOfRestaurant(ownerId, restaurantId)) {
            throw new UnauthorizedException("User not owner of this restaurant");
        }
    }
}