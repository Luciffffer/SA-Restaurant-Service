package be.kdg.sa.restaurantservice.api.restaurant.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record AddDishDto(
        @NotBlank(message = "Name is required")
        String name,

        @NotBlank(message = "Description is required")
        String description,

        @Pattern(regexp = "^https?://.*", message = "Dish image URL must be a valid HTTP/HTTPS URL")
        String imageUrl,

        @Min(0)
        double price
) { }
