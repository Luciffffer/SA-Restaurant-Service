package be.kdg.sa.restaurantservice.domain;

import be.kdg.sa.restaurantservice.domain.schedule.WeeklySchedule;

public class Restaurant {

    private long id;

    private String name;
    private String contactEmail;
    private boolean manuallyClosed;
    private String logoUrl;

    private Address address;
    private WeeklySchedule weeklySchedule;
    private RestaurantType restaurantType;

    private Owner owner;

}
