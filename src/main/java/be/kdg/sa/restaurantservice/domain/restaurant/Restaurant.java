package be.kdg.sa.restaurantservice.domain.restaurant;

import be.kdg.sa.restaurantservice.domain.restaurant.schedule.WeeklySchedule;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.util.ArrayList;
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
        this(id, info, weeklySchedule, new ArrayList<>());
    }

    public Restaurant(
            RestaurantId id,
            RestaurantInfo info,
            WeeklySchedule weeklySchedule,
            List<Dish> menu
    ) {
        this.id = id;
        this.info = info;
        this.weeklySchedule = weeklySchedule;
        this.menu = menu != null ? new ArrayList<>(menu) : new ArrayList<>();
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

    public List<Dish> getMenu() {
        return menu;
    }

    // Methods to manage menu (add, update, remove dishes) can be added here

    public Dish addDish(
            final String name,
            final String description,
            final String imageUrl,
            final Money price
    ) {
        var dish = Dish.create(
                DishId.create(),
                name,
                description,
                imageUrl,
                price
        );
        this.menu.add(dish);
        return dish;
    }

}
