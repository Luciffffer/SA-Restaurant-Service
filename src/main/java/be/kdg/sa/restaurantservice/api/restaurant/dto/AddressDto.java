package be.kdg.sa.restaurantservice.api.restaurant.dto;

import be.kdg.sa.restaurantservice.domain.restaurant.Address;
import jakarta.validation.constraints.NotBlank;

public record AddressDto(

        @NotBlank(message = "Street is required")
        String street,

        @NotBlank(message = "Number is required")
        String number,

        @NotBlank(message = "City is required")
        String city,

        @NotBlank(message = "Postal code is required")
        String postalCode,

        @NotBlank(message = "Country is required")
        String country
) {
    public static AddressDto from(Address address) {
        return new AddressDto(
                address.street(),
                address.number(),
                address.city(),
                address.postalCode(),
                address.country()
        );
    }
}
