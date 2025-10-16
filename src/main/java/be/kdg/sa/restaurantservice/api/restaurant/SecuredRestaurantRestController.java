package be.kdg.sa.restaurantservice.api.restaurant;

import be.kdg.sa.restaurantservice.api.restaurant.dto.AddDishDto;
import be.kdg.sa.restaurantservice.api.restaurant.dto.DishDto;
import be.kdg.sa.restaurantservice.api.restaurant.dto.RestaurantDishesResponse;
import be.kdg.sa.restaurantservice.api.restaurant.dto.RestaurantDto;
import be.kdg.sa.restaurantservice.application.restaurant.RestaurantService;
import be.kdg.sa.restaurantservice.domain.restaurant.PriceCategoryDomainService;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/secured/restaurants")
public class SecuredRestaurantRestController {

    private final RestaurantService restaurants;
    private final PriceCategoryDomainService priceCategoryDomainService;

    public SecuredRestaurantRestController(
            final RestaurantService restaurants,
            final PriceCategoryDomainService priceCategoryDomainService
    ) {
        this.restaurants = restaurants;
        this.priceCategoryDomainService = priceCategoryDomainService;
    }

    @PostMapping
    @PreAuthorize("hasRole('owner')")
    public ResponseEntity<RestaurantDto> add(@Valid @RequestBody RestaurantDto restaurantDto) {
        var restaurant = restaurants.add(restaurantDto);
        return ResponseEntity.ok(RestaurantDto.from(restaurant, priceCategoryDomainService));
    }

    @PostMapping("/{restaurantId}/manually-open")
    @PreAuthorize("hasRole('owner')")
    public ResponseEntity<RestaurantDto> overrideToOpen(
            @PathVariable UUID restaurantId
    ) {
        var restaurant = restaurants.overrideToOpen(new RestaurantId(restaurantId));
        return ResponseEntity.ok(RestaurantDto.from(restaurant, priceCategoryDomainService));
    }

    @PostMapping("/{restaurantId}/manually-close")
    @PreAuthorize("hasRole('owner')")
    public ResponseEntity<RestaurantDto> overrideToClose(
            @PathVariable UUID restaurantId
    ) {
        var restaurant = restaurants.overrideToClose(new RestaurantId(restaurantId));
        return ResponseEntity.ok(RestaurantDto.from(restaurant, priceCategoryDomainService));
    }

    @PostMapping("/{restaurantId}/reset-manual-override")
    @PreAuthorize("hasRole('owner')")
    public ResponseEntity<RestaurantDto> resetManualOverride(
            @PathVariable UUID restaurantId
    ) {
        var restaurant = restaurants.resetManualOverride(new RestaurantId(restaurantId));
        return ResponseEntity.ok(RestaurantDto.from(restaurant, priceCategoryDomainService));
    }

    // Dishes

    @PostMapping("/{restaurantId}/dishes")
    @PreAuthorize("hasRole('owner')")
    public ResponseEntity<DishDto> addDish(
            @PathVariable UUID restaurantId,
            @Valid @RequestBody AddDishDto dishDto
    ) {
        var dish = restaurants.addDish(new RestaurantId(restaurantId), dishDto);
        return ResponseEntity.ok(DishDto.from(dish));
    }

    @PatchMapping("/{restaurantId}/dishes/{dishId}/draft")
    @PreAuthorize("hasRole('owner')")
    public ResponseEntity<DishDto> updateDish(
            @PathVariable UUID restaurantId,
            @PathVariable UUID dishId,
            @Valid @RequestBody AddDishDto dishDto
    ) {
        var dish = restaurants.reviseDishDraft(
                new RestaurantId(restaurantId),
                new DishId(dishId),
                dishDto
        );
        return ResponseEntity.ok(DishDto.from(dish));
    }

    @PostMapping("/{restaurantId}/dishes/{dishId}/publish")
    @PreAuthorize("hasRole('owner')")
    public ResponseEntity<DishDto> publishDish(
            @PathVariable UUID restaurantId,
            @PathVariable UUID dishId
    ) {
        var dish = restaurants.publishDish(new RestaurantId(restaurantId), new DishId(dishId));
        return ResponseEntity.ok(DishDto.from(dish));
    }

    @PostMapping("/{restaurantId}/dishes/{dishId}/unpublish")
    @PreAuthorize("hasRole('owner')")
    public ResponseEntity<DishDto> unpublishDish(
            @PathVariable UUID restaurantId,
            @PathVariable UUID dishId
    ) {
        var dish = restaurants.unpublishDish(new RestaurantId(restaurantId), new DishId(dishId));
        return ResponseEntity.ok(DishDto.from(dish));
    }

    @PostMapping("/{restaurantId}/dishes/publish-all")
    @PreAuthorize("hasRole('owner')")
    public ResponseEntity<RestaurantDishesResponse> publishAllDishes(
            @PathVariable UUID restaurantId
    ) {
        var restaurant = restaurants.publishAllDishes(new RestaurantId(restaurantId));
        return ResponseEntity.ok(RestaurantDishesResponse.from(restaurant));
    }

    @PostMapping("/{restaurantId}/dishes/{dishId}/out-of-stock")
    @PreAuthorize("hasRole('owner')")
    public ResponseEntity<DishDto> markDishOutOfStock(
            @PathVariable UUID restaurantId,
            @PathVariable UUID dishId
    ) {
        var dish = restaurants.markDishOutOfStock(new RestaurantId(restaurantId), new DishId(dishId), true);
        return ResponseEntity.ok(DishDto.from(dish));
    }

    @PostMapping("/{restaurantId}/dishes/{dishId}/back-in-stock")
    @PreAuthorize("hasRole('owner')")
    public ResponseEntity<DishDto> markDishBackInStock(
            @PathVariable UUID restaurantId,
            @PathVariable UUID dishId
    ) {
        var dish = restaurants.markDishOutOfStock(new RestaurantId(restaurantId), new DishId(dishId), false);
        return ResponseEntity.ok(DishDto.from(dish));
    }
}