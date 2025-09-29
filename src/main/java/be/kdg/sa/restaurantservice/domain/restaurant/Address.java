package be.kdg.sa.restaurantservice.domain.restaurant;

public record Address(
        String street,
        String number,
        String city,
        String postalCode,
        String country
) {
}
