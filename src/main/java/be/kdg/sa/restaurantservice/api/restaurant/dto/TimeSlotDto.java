package be.kdg.sa.restaurantservice.api.restaurant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record TimeSlotDto(
        @NotBlank(message = "Open time is required")
        @Pattern(regexp = "^\\d{2}:\\d{2}$", message = "Open time must be in HH:MM format")
        String open,

        @NotBlank(message = "Close time is required")
        @Pattern(regexp = "^\\d{2}:\\d{2}$", message = "Close time must be in HH:MM format")
        String close
) {
}
