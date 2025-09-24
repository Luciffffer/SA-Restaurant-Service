package be.kdg.sa.restaurantservice.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record TimeSlotDto(
        @NotBlank(message = "Open time is required")
        @Pattern(regexp = "^\\d{4}$", message = "Open time must be in HHMM format")
        String open,

        @NotBlank(message = "Close time is required")
        @Pattern(regexp = "^\\d{4}$", message = "Close time must be in HHMM format")
        String close
) {
}
