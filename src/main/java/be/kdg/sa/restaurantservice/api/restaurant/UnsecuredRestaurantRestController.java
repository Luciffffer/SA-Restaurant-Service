package be.kdg.sa.restaurantservice.api.restaurant;

import be.kdg.sa.restaurantservice.api.restaurant.dto.DishDto;
import be.kdg.sa.restaurantservice.api.restaurant.dto.RestaurantDishesResponse;
import be.kdg.sa.restaurantservice.api.restaurant.dto.RestaurantDto;
import be.kdg.sa.restaurantservice.application.restaurant.RestaurantService;
import be.kdg.sa.restaurantservice.domain.restaurant.PriceCategoryDomainService;
import be.kdg.sa.restaurantservice.domain.restaurant.Restaurant;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/public/restaurants")
public class UnsecuredRestaurantRestController {

    private final RestaurantService restaurants;
    private final PriceCategoryDomainService priceCategoryDomainService;

    public UnsecuredRestaurantRestController(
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

    @GetMapping("/{id}/is-open")
    public ResponseEntity<Boolean> isOpen(@PathVariable UUID id) {
        final RestaurantId restaurantId = new RestaurantId(id);
        final Restaurant restaurant = restaurants.getById(restaurantId);

        return ResponseEntity.ok(restaurant.isOpen());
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
}