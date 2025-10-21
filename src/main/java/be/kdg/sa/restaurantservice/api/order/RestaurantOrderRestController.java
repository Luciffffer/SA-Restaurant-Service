package be.kdg.sa.restaurantservice.api.order;

import be.kdg.sa.restaurantservice.api.order.dto.RejectRestaurantOrderRequest;
import be.kdg.sa.restaurantservice.api.order.dto.RestaurantOrderDto;
import be.kdg.sa.restaurantservice.api.security.AuthenticatedUserProvider;
import be.kdg.sa.restaurantservice.application.order.RestaurantOrderService;
import be.kdg.sa.restaurantservice.domain.order.OrderId;
import be.kdg.sa.restaurantservice.domain.owner.OwnerId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/orders")
public class RestaurantOrderRestController {

    private final RestaurantOrderService restaurantOrders;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public RestaurantOrderRestController(RestaurantOrderService restaurantOrders, AuthenticatedUserProvider authenticatedUserProvider) {
        this.restaurantOrders = restaurantOrders;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @GetMapping
    @PreAuthorize("hasRole('owner')")
    public ResponseEntity<List<RestaurantOrderDto>> getOrders(
            @PathVariable UUID restaurantId
    ) {
        var orders = restaurantOrders.getOrdersByRestaurantIdAndOwnerId(new RestaurantId(restaurantId), new OwnerId(authenticatedUserProvider.getUserId()));
        return ResponseEntity.ok(orders.stream()
                .map(RestaurantOrderDto::from)
                .toList());
    }

    @PostMapping("/{orderId}/accept")
    @PreAuthorize("hasRole('owner')")
    public ResponseEntity<RestaurantOrderDto> acceptOrder(
            @PathVariable UUID restaurantId,
            @PathVariable UUID orderId
    ) {
        var order = restaurantOrders.acceptOrder(
                new OrderId(orderId),
                new RestaurantId(restaurantId),
                new OwnerId(authenticatedUserProvider.getUserId())
        );
        return ResponseEntity.ok(RestaurantOrderDto.from(order));
    }

    @PostMapping("/{orderId}/reject")
    @PreAuthorize("hasRole('owner')")
    public ResponseEntity<RestaurantOrderDto> rejectOrder(
            @PathVariable UUID restaurantId,
            @PathVariable UUID orderId,
            @RequestBody RejectRestaurantOrderRequest request) {
        restaurantOrders.rejectOrder(
                new OrderId(orderId),
                new RestaurantId(restaurantId),
                new OwnerId(authenticatedUserProvider.getUserId()),
                request.reason()
        );
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{orderId}/preparing")
    @PreAuthorize("hasRole('owner')")
    public ResponseEntity<RestaurantOrderDto> markOrderAsPreparing(
            @PathVariable UUID restaurantId,
            @PathVariable UUID orderId
    ) {
        var order = restaurantOrders.markOrderAsPreparing(
                new OrderId(orderId),
                new RestaurantId(restaurantId),
                new OwnerId(authenticatedUserProvider.getUserId())
        );
        return ResponseEntity.ok(RestaurantOrderDto.from(order));
    }

    @PostMapping("/{orderId}/ready-for-pickup")
    @PreAuthorize("hasRole('owner')")
    public ResponseEntity<RestaurantOrderDto> markOrderAsReadyForPickup(
            @PathVariable UUID restaurantId,
            @PathVariable UUID orderId
    ) {
        var order = restaurantOrders.markOrderAsReadyForPickup(
                new OrderId(orderId),
                new RestaurantId(restaurantId),
                new OwnerId(authenticatedUserProvider.getUserId())
        );
        return ResponseEntity.ok(RestaurantOrderDto.from(order));
    }

}
