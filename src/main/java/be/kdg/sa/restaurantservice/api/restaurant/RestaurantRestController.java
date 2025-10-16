package be.kdg.sa.restaurantservice.api.restaurant;

import be.kdg.sa.restaurantservice.api.restaurant.dto.AddDishDto;
import be.kdg.sa.restaurantservice.api.restaurant.dto.DishDto;
import be.kdg.sa.restaurantservice.api.restaurant.dto.RestaurantDishesResponse;
import be.kdg.sa.restaurantservice.api.restaurant.dto.RestaurantDto;
import be.kdg.sa.restaurantservice.application.restaurant.RestaurantService;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import be.kdg.sa.restaurantservice.domain.restaurant.PriceCategoryDomainService;
import be.kdg.sa.restaurantservice.domain.restaurant.Restaurant;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantRestController {

    private final RestaurantService restaurants;
    private final PriceCategoryDomainService priceCategoryDomainService;

    public RestaurantRestController(
            final RestaurantService restaurants,
            final PriceCategoryDomainService priceCategoryDomainService
    ) {
        this.restaurants = restaurants;
        this.priceCategoryDomainService = priceCategoryDomainService;
    }

    @GetMapping
    public ResponseEntity<List<RestaurantDto>> getAll() {
        List<RestaurantDto> restaurants = this.restaurants.getAll()
                .stream()
                .map(restaurant -> RestaurantDto.from(restaurant, priceCategoryDomainService))
                .toList();
        return ResponseEntity.ok(restaurants);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantDto> getById(@PathVariable UUID id) {
        final Restaurant restaurant = restaurants.getById(new RestaurantId(id));
        return ResponseEntity.ok(RestaurantDto.from(restaurant, priceCategoryDomainService));
    }

    @GetMapping("/{id}/is-open")
    public ResponseEntity<Boolean> isOpen(@PathVariable UUID id) {
        final RestaurantId restaurantId = new RestaurantId(id);
        final Restaurant restaurant = restaurants.getById(restaurantId);

        return ResponseEntity.ok(restaurant.isOpen());
    }

    @PostMapping
    public ResponseEntity<RestaurantDto> add(@Valid @RequestBody RestaurantDto restaurantDto) {
        var restaurant = restaurants.add(restaurantDto);
        return ResponseEntity.ok(RestaurantDto.from(restaurant, priceCategoryDomainService));
    }

    @PostMapping("/{restaurantId}/manually-open")
    public ResponseEntity<RestaurantDto> overrideToOpen(
            @PathVariable UUID restaurantId
    ) {
        var restaurant = restaurants.overrideToOpen(new RestaurantId(restaurantId));
        return ResponseEntity.ok(RestaurantDto.from(restaurant, priceCategoryDomainService));
    }

    @PostMapping("/{restaurantId}/manually-close")
    public ResponseEntity<RestaurantDto> overrideToClose(
            @PathVariable UUID restaurantId
    ) {
        var restaurant = restaurants.overrideToClose(new RestaurantId(restaurantId));
        return ResponseEntity.ok(RestaurantDto.from(restaurant, priceCategoryDomainService));
    }

    @PostMapping("/{restaurantId}/reset-manual-override")
    public ResponseEntity<RestaurantDto> resetManualOverride(
            @PathVariable UUID restaurantId
    ) {
        var restaurant = restaurants.resetManualOverride(new RestaurantId(restaurantId));
        return ResponseEntity.ok(RestaurantDto.from(restaurant, priceCategoryDomainService));
    }

    // Dishes

    @GetMapping("/{restaurantId}/dishes")
    public ResponseEntity<RestaurantDishesResponse> getDishes(
            @PathVariable UUID restaurantId
    ) {
        var restaurant = restaurants.getById(new RestaurantId(restaurantId));
        return ResponseEntity.ok(RestaurantDishesResponse.from(restaurant));
    }

    @GetMapping("/{restaurantId}/dishes/by-ids")
    public ResponseEntity<List<DishDto>> getDishesByIds(
            @PathVariable UUID restaurantId,
            @RequestParam List<UUID> dishIds
    ) {
        var restaurant = restaurants.getById(new RestaurantId(restaurantId));
        var dishes = restaurant.findDishesByIds(dishIds.stream().map(DishId::new).toList());
        return ResponseEntity.ok(dishes.stream().map(DishDto::from).toList());
    }

    @GetMapping("/{restaurantId}/dishes/{dishId}")
    public ResponseEntity<DishDto> getDish(
            @PathVariable UUID restaurantId,
            @PathVariable UUID dishId) {

        var restaurant = restaurants.getById(new RestaurantId(restaurantId));

        var dish = restaurant.findDishById(new DishId(dishId));
        return ResponseEntity.ok(DishDto.from(dish));
    }


    @PostMapping("/{restaurantId}/dishes")
    public ResponseEntity<DishDto> addDish(
            @PathVariable UUID restaurantId,
            @Valid @RequestBody AddDishDto dishDto
    ) {
        var dish = restaurants.addDish(restaurantId, dishDto);
        return ResponseEntity.ok(DishDto.from(dish));
    }

    @PatchMapping("/{restaurantId}/dishes/{dishId}/draft")
    public ResponseEntity<DishDto> updateDish(
            @PathVariable UUID restaurantId,
            @PathVariable UUID dishId,
            @Valid @RequestBody AddDishDto dishDto
    ) {
        var dish = restaurants.reviseDishDraft(
                restaurantId,
                dishId,
                dishDto
        );
        return ResponseEntity.ok(DishDto.from(dish));
    }

    @PostMapping("/{restaurantId}/dishes/{dishId}/publish")
    public ResponseEntity<DishDto> publishDish(
            @PathVariable UUID restaurantId,
            @PathVariable UUID dishId
    ) {
        var dish = restaurants.publishDish(restaurantId, dishId);
        return ResponseEntity.ok(DishDto.from(dish));
    }

    @PostMapping("/{restaurantId}/dishes/{dishId}/unpublish")
    public ResponseEntity<DishDto> unpublishDish(
            @PathVariable UUID restaurantId,
            @PathVariable UUID dishId
    ) {
        var dish = restaurants.unpublishDish(restaurantId, dishId);
        return ResponseEntity.ok(DishDto.from(dish));
    }

    @PostMapping("/{restaurantId}/dishes/publish-all")
    public ResponseEntity<RestaurantDishesResponse> publishAllDishes(
            @PathVariable UUID restaurantId
    ) {
        var restaurant = restaurants.publishAllDishes(restaurantId);
        return ResponseEntity.ok(RestaurantDishesResponse.from(restaurant));
    }

    @PostMapping("/{restaurantId}/dishes/{dishId}/out-of-stock")
    public ResponseEntity<DishDto> markDishOutOfStock(
            @PathVariable UUID restaurantId,
            @PathVariable UUID dishId
    ) {
        var dish = restaurants.markDishOutOfStock(restaurantId, dishId, true);
        return ResponseEntity.ok(DishDto.from(dish));
    }

    @PostMapping("/{restaurantId}/dishes/{dishId}/back-in-stock")
    public ResponseEntity<DishDto> markDishBackInStock(
            @PathVariable UUID restaurantId,
            @PathVariable UUID dishId
    ) {
        var dish = restaurants.markDishOutOfStock(restaurantId, dishId, false);
        return ResponseEntity.ok(DishDto.from(dish));
    }
}