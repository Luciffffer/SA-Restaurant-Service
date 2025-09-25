package be.kdg.sa.restaurantservice.api;

import be.kdg.sa.restaurantservice.api.dto.AddDishDto;
import be.kdg.sa.restaurantservice.api.dto.DishDto;
import be.kdg.sa.restaurantservice.api.dto.RestaurantDishesResponse;
import be.kdg.sa.restaurantservice.api.dto.RestaurantDto;
import be.kdg.sa.restaurantservice.application.RestaurantService;
import be.kdg.sa.restaurantservice.domain.exceptions.NotFoundException;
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

    public RestaurantRestController(final RestaurantService restaurants) {
        this.restaurants = restaurants;
    }

    @GetMapping
    public ResponseEntity<List<RestaurantDto>> getAll() {
        List<RestaurantDto> restaurants = this.restaurants.getAll()
                .stream()
                .map(RestaurantDto::from)
                .toList();
        return ResponseEntity.ok(restaurants);
    }

    @PostMapping
    public ResponseEntity<RestaurantDto> add(@Valid @RequestBody RestaurantDto restaurantDto) {
        var restaurant = restaurants.add(restaurantDto);
        return ResponseEntity.ok(RestaurantDto.from(restaurant));
    }

    // Dishes

    @GetMapping("/{restaurantId}/dishes")
    public ResponseEntity<RestaurantDishesResponse> getDishes(
            @PathVariable UUID restaurantId
    ) {
        var restaurant = restaurants.getById(new RestaurantId(restaurantId));
        return ResponseEntity.ok(RestaurantDishesResponse.from(restaurant));
    }

    @PostMapping("/{restaurantId}/dishes")
    public ResponseEntity<DishDto> addDish(
            @PathVariable UUID restaurantId,
            @Valid @RequestBody AddDishDto dishDto
    ) {
        var dish = restaurants.addDish(restaurantId, dishDto);
        return ResponseEntity.ok(DishDto.from(dish));
    }

}
