package be.kdg.sa.restaurantservice.application.order;

import be.kdg.sa.restaurantservice.domain.exceptions.UnauthorizedException;
import be.kdg.sa.restaurantservice.application.restaurant.RestaurantService;
import be.kdg.sa.restaurantservice.application.security.SecurityService;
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
    private final SecurityService securityService;

    public RestaurantOrderService(
            RestaurantOrderRepository restaurantOrders,
            DomainEventPublisher domainEventPublisher, RestaurantService restaurantService, SecurityService securityService
    ) {
        this.restaurantOrders = restaurantOrders;
        this.domainEventPublisher = domainEventPublisher;
        this.restaurantService = restaurantService;
        this.securityService = securityService;
    }

    public List<RestaurantOrder> getOrdersByRestaurantId(RestaurantId restaurantId) {
        verifyOwnership(restaurantId);
        return restaurantOrders.findByRestaurantId(restaurantId);
    }

    private RestaurantOrder getOrderByIdAndRestaurantId(OrderId orderId, RestaurantId restaurantId) {
        verifyOwnership(restaurantId);
        var order = restaurantOrders.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        if (!order.getRestaurantId().equals(restaurantId)) {
            throw new NotFoundException("Restaurant not found");
        }

        return order;
    }

    public RestaurantOrder acceptOrder(OrderId orderId, RestaurantId restaurantId) {
        verifyOwnership(restaurantId);
        var order = getOrderByIdAndRestaurantId(orderId, restaurantId);
        order.accept();
        domainEventPublisher.publishEvents(order);
        restaurantOrders.save(order);
        return order;
    }

    public void rejectOrder(OrderId orderId, RestaurantId restaurantId, String reason) {
        verifyOwnership(restaurantId);
        var order = getOrderByIdAndRestaurantId(orderId, restaurantId);
        order.reject(reason);
        domainEventPublisher.publishEvents(order);
        restaurantOrders.delete(order);
    }

    public RestaurantOrder markOrderAsPreparing(OrderId orderId, RestaurantId restaurantId) {
        verifyOwnership(restaurantId);
        var order = getOrderByIdAndRestaurantId(orderId, restaurantId);
        order.markPreparing();
        domainEventPublisher.publishEvents(order);
        restaurantOrders.save(order);
        return order;
    }

    public RestaurantOrder markOrderAsReadyForPickup(OrderId orderId, RestaurantId restaurantId) {
        verifyOwnership(restaurantId);
        var order = getOrderByIdAndRestaurantId(orderId, restaurantId);
        order.markReadyForPickup();
        domainEventPublisher.publishEvents(order);
        restaurantOrders.save(order);
        return order;
    }

    private void verifyOwnership(RestaurantId restaurantId) {
        // This is the owner (user) that comes out of the security context
        OwnerId currentOwnerId = new OwnerId(securityService.getUserId());

        if (!restaurantService.isOwnerOfRestaurant(currentOwnerId, restaurantId)) {
            throw new UnauthorizedException("User not owner of this restaurant");
        }
    }
}
