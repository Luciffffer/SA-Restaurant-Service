package be.kdg.sa.restaurantservice.application.order.applicationevents;

import be.kdg.sa.restaurantservice.domain.order.events.OrderAcceptedEvent;

import java.util.UUID;

// With this architecture, an application event is always a copy of a domain event,
// with possibly some extra information added.

public class OrderAcceptedApplicationEvent extends OrderAcceptedEvent {
    public static final String EVENT_TYPE = "OrderAccepted";
    private final String restaurantName;
    private final String restaurantStreet;
    private final String restaurantNumber;
    private final String restaurantPostalCode;
    private final String restaurantCity;
    private final String restaurantCountry;

    public OrderAcceptedApplicationEvent(
            UUID orderId,
            UUID restaurantId,
            String restaurantName,
            String restaurantStreet,
            String restaurantNumber,
            String restaurantPostalCode,
            String restaurantCity,
            String restaurantCountry
    ) {
        super(orderId, restaurantId);
        this.restaurantName = restaurantName;
        this.restaurantStreet = restaurantStreet;
        this.restaurantNumber = restaurantNumber;
        this.restaurantPostalCode = restaurantPostalCode;
        this.restaurantCity = restaurantCity;
        this.restaurantCountry = restaurantCountry;
    }

    // Getters

    public String getRestaurantName() {
        return restaurantName;
    }

    public String getRestaurantStreet() {
        return restaurantStreet;
    }

    public String getRestaurantNumber() {
        return restaurantNumber;
    }

    public String getRestaurantPostalCode() {
        return restaurantPostalCode;
    }

    public String getRestaurantCity() {
        return restaurantCity;
    }

    public String getRestaurantCountry() {
        return restaurantCountry;
    }
}
