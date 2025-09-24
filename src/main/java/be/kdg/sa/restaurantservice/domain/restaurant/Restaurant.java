package be.kdg.sa.restaurantservice.domain.restaurant;

import be.kdg.sa.restaurantservice.domain.Address;
import be.kdg.sa.restaurantservice.domain.schedule.WeeklySchedule;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.util.List;

@AggregateRoot
public class Restaurant {

    @Identity
    private final RestaurantId id;

    private RestaurantInfo info;
    private WeeklySchedule weeklySchedule;

    private List<Dish> menu;

    public Restaurant(
            RestaurantId id,
            RestaurantInfo info,
            WeeklySchedule weeklySchedule
    ) {
        this.id = id;
        this.info = info;
        this.weeklySchedule = weeklySchedule;
    }

    // Getters

    public RestaurantId getId() {
        return id;
    }

    public RestaurantInfo getInfo() {
        return info;
    }

    public WeeklySchedule getWeeklySchedule() {
        return weeklySchedule;
    }

}
