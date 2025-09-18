package be.kdg.sa.restaurantservice.domain;

public record Address(
        String street,
        String number,
        String city,
        String postalCode,
        String country
) {
}
