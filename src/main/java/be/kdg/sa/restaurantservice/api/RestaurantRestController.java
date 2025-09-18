package be.kdg.sa.restaurantservice.api;

import be.kdg.sa.restaurantservice.domain.Restaurant;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/owners/{ownerId}/restaurant")
public class RestaurantRestController {

    @GetMapping
    public ResponseEntity<Restaurant> getRestaurant() {
        return ResponseEntity.ok().build();
    }

    @PostMapping
    public ResponseEntity<Restaurant> addRestaurant() {
        return ResponseEntity.ok().build();
    }

}
