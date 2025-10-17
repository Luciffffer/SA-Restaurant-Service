package be.kdg.sa.restaurantservice.domain.exceptions;

public class OwnerAlreadyHasRestaurantException extends RuntimeException {
    public OwnerAlreadyHasRestaurantException(String message) {
        super(message);
    }
}