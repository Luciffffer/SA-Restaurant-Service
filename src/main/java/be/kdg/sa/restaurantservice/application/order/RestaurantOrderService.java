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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RestaurantOrderService {

    private final RestaurantOrderRepository restaurantOrders;
    private final DomainEventPublisher domainEventPublisher;
    private final RestaurantService restaurantService;
    private static final Logger log = LoggerFactory.getLogger(RestaurantOrderService.class);

    public RestaurantOrderService(
            RestaurantOrderRepository restaurantOrders,
            DomainEventPublisher domainEventPublisher, RestaurantService restaurantService
    ) {
        this.restaurantOrders = restaurantOrders;
        this.domainEventPublisher = domainEventPublisher;
        this.restaurantService = restaurantService;
    }

    public List<RestaurantOrder> getOrdersByRestaurantIdAndOwnerId(RestaurantId restaurantId, OwnerId ownerId) {
        log.debug("Fetching orders for restaurant {} and owner {}", restaurantId, ownerId);
        verifyOwnership(restaurantId, ownerId);

        var orders = this.restaurantOrders.findByRestaurantId(restaurantId);

        log.info("Fetched {} orders for restaurant {} and owner {}",
                orders.size(), restaurantId, ownerId);

        return orders;
    }

    private RestaurantOrder getOrderByIdAndRestaurantIdAndOwnerId(OrderId orderId, RestaurantId restaurantId, OwnerId ownerId) {
        log.debug("Fetching order for restaurant {} and owner {}", restaurantId, ownerId);
        verifyOwnership(restaurantId, ownerId);

        var order = restaurantOrders.findById(orderId)
                .orElseThrow(() -> {
                    log.warn("Order {} not found for restaurant {} and owner {}", orderId, restaurantId, ownerId);
                    return new NotFoundException("Order not found");
                });

        if (!order.getRestaurantId().equals(restaurantId)) {
            log.warn("Order {} does not belong to restaurant {}", orderId, restaurantId);
            throw new NotFoundException("Restaurant not found");
        }
        log.debug("Successfully fetched order {} for restaurant {} and owner {}", orderId, restaurantId, ownerId);
        return order;
    }

    public RestaurantOrder acceptOrder(OrderId orderId, RestaurantId restaurantId, OwnerId ownerId) {
        log.debug("Accepting order {} for restaurant {}", orderId, restaurantId);
        verifyOwnership(restaurantId, ownerId);
        var order = getOrderByIdAndRestaurantIdAndOwnerId(orderId, restaurantId, ownerId);
        order.accept();
        domainEventPublisher.publishEvents(order);
        restaurantOrders.save(order);
        log.info("Accepted order {} for restaurant {}", orderId, restaurantId);
        return order;
    }

    public void rejectOrder(OrderId orderId, RestaurantId restaurantId, OwnerId ownerId, String reason) {
        log.debug("Rejecting order {} for restaurant {}", orderId, restaurantId);
        verifyOwnership(restaurantId, ownerId);
        var order = getOrderByIdAndRestaurantIdAndOwnerId(orderId, restaurantId, ownerId);
        order.reject(reason);
        domainEventPublisher.publishEvents(order);
        restaurantOrders.delete(order);
        log.info("Rejected order {} for restaurant {}", orderId, restaurantId);
    }

    public RestaurantOrder markOrderAsPreparing(OrderId orderId, RestaurantId restaurantId, OwnerId ownerId) {
        log.debug("Marking order {} as preparing for restaurant {}", orderId, restaurantId);
        verifyOwnership(restaurantId, ownerId);
        var order = getOrderByIdAndRestaurantIdAndOwnerId(orderId, restaurantId, ownerId);
        order.markPreparing();
        domainEventPublisher.publishEvents(order);
        restaurantOrders.save(order);
        log.info("Marked order {} as preparing for restaurant {}", orderId, restaurantId);
        return order;
    }

    public RestaurantOrder markOrderAsReadyForPickup(OrderId orderId, RestaurantId restaurantId, OwnerId ownerId) {
        log.debug("Marking order {} as ready for pickup for restaurant {}", orderId, restaurantId);
        verifyOwnership(restaurantId, ownerId);
        var order = getOrderByIdAndRestaurantIdAndOwnerId(orderId, restaurantId, ownerId);
        order.markReadyForPickup();
        domainEventPublisher.publishEvents(order);
        restaurantOrders.save(order);
        log.info("Marked order {} as ready for pickup for restaurant {}", orderId, restaurantId);
        return order;
    }

    private void verifyOwnership(RestaurantId restaurantId, OwnerId ownerId) {
        log.debug("Verifying ownership for restaurant {} and owner {}", restaurantId, ownerId);
        if (!restaurantService.isOwnerOfRestaurant(ownerId, restaurantId)) {
            log.warn("Owner {} is not owner of restaurant {}", ownerId, restaurantId);
            throw new UnauthorizedException("User not owner of this restaurant");
        }
        log.info("Successfully verified ownership for restaurant {}", restaurantId);
    }
}