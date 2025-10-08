package be.kdg.sa.restaurantservice.api.order;

import be.kdg.sa.restaurantservice.api.order.dto.RestaurantOrderDto;
import be.kdg.sa.restaurantservice.application.order.RestaurantOrderService;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/orders")
public class RestaurantOrderRestController {

    private final RestaurantOrderService restaurantOrderService;

    public RestaurantOrderRestController(RestaurantOrderService restaurantOrderService) {
        this.restaurantOrderService = restaurantOrderService;
    }

    @GetMapping
    public ResponseEntity<List<RestaurantOrderDto>> getOrders(
            @PathVariable UUID restaurantId
    ) {
        var order = restaurantOrderService.getOrdersByRestaurantId(new RestaurantId(restaurantId));
        return ResponseEntity.ok(order.stream()
                .map(RestaurantOrderDto::from)
                .toList());
    }

}
