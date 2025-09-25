package be.kdg.sa.restaurantservice.api;

import be.kdg.sa.restaurantservice.application.RestaurantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurants;

    public RestaurantController(final RestaurantService restaurants) {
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
    public ResponseEntity<RestaurantDto> add(@RequestBody RestaurantDto restaurantDto) {
        var restaurant = restaurants.add(restaurantDto);
        return ResponseEntity.ok(RestaurantDto.from(restaurant));
    }

}
