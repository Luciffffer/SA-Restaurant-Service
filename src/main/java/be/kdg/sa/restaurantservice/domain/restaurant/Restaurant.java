package be.kdg.sa.restaurantservice.domain.restaurant;

import be.kdg.sa.restaurantservice.domain.DomainEvent;
import be.kdg.sa.restaurantservice.domain.exceptions.NotFoundException;
import be.kdg.sa.restaurantservice.domain.owner.OwnerId;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.Dish;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.Money;
import be.kdg.sa.restaurantservice.domain.restaurant.events.DishPublishedEvent;
import be.kdg.sa.restaurantservice.domain.restaurant.schedule.WeeklySchedule;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@AggregateRoot
public class Restaurant extends be.kdg.sa.restaurantservice.domain.AggregateRoot {

    public static final int MAX_PUBLISHED_DISHES = 10;

    @Identity
    private final RestaurantId id;
    private final OwnerId ownerId;
    private RestaurantInfo info;
    private WeeklySchedule weeklySchedule;
    private ManualOperationState manualOperationState;

    private List<Dish> menu;

    public Restaurant(
            RestaurantId id,
            RestaurantInfo info,
            WeeklySchedule weeklySchedule, OwnerId ownerId
    ) {
        this(id, ownerId, info, weeklySchedule, new ArrayList<>(), ManualOperationState.AUTOMATIC);
    }

    public Restaurant(
            RestaurantId id, OwnerId ownerId,
            RestaurantInfo info,
            WeeklySchedule weeklySchedule,
            List<Dish> menu,
            ManualOperationState manualOperationState
    ) {
        this.id = id;
        this.ownerId = ownerId;
        this.info = info;
        this.weeklySchedule = weeklySchedule;
        this.menu = menu != null ? new ArrayList<>(menu) : new ArrayList<>();
        this.manualOperationState = manualOperationState;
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

    public ManualOperationState getManualOperationState() {
        return manualOperationState;
    }

    public OwnerId getOwnerId() {
        return ownerId;
    }

    public boolean isOpen() {
        var now = LocalDateTime.now();

        return switch (manualOperationState) {
            case MANUALLY_OPEN -> true;
            case MANUALLY_CLOSED -> false;
            case AUTOMATIC -> weeklySchedule.isOpenAt(now.getDayOfWeek(), now.toLocalTime());
        };
    }

    // Setters / Updaters

    public void overrideToOpen() {
        this.manualOperationState = ManualOperationState.MANUALLY_OPEN;
    }

    public void overrideToClosed() {
        this.manualOperationState = ManualOperationState.MANUALLY_CLOSED;
    }

    public void resetManualOverride() {
        this.manualOperationState = ManualOperationState.AUTOMATIC;
    }

    // Methods to manage menu (add, update, remove dishes) can be added here

    public Dish findDishById(
            final DishId dishId
    ) {
        return menu.stream()
                .filter(dish -> dish.getId().equals(dishId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Dish with id " + dishId.value() + " not found in restaurant " + id.value()));
    }

    public long getPublishedDishCount() {
        return menu.stream()
                .filter(Dish::isPublished)
                .count();
    }

    public List<Dish> getPublishedDishes() {
        return menu.stream()
                .filter(Dish::isPublished)
                .toList();
    }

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

    public Dish publishDish(
            final DishId dishId
    ) {
        validatePublishedDishLimit();
        var dish = findDishById(dishId);
        dish.publish();

        addDomainEvent(new DishPublishedEvent(this.id, dishId));

        return dish;
    }

    public Dish unpublishDish(
            final DishId dishId
    ) {
        var dish = findDishById(dishId);
        dish.unpublish();
        return dish;
    }

    public void publishDishes(final List<DishId> dishIds) {
        var currentPublishedCount = getPublishedDishCount();
        if (currentPublishedCount + dishIds.size() > MAX_PUBLISHED_DISHES) {
            throw new IllegalStateException("Cannot publish " + dishIds.size() +
                    " dishes. Would exceed maximum of " + MAX_PUBLISHED_DISHES + " dishes.");
        }

        for (var dishId : dishIds) {
            var dish = findDishById(dishId);
            dish.publish();
            addDomainEvent(new DishPublishedEvent(this.id, dishId));
        }
    }

    public void publishAllDishes() {
        publishDishes(
                menu.stream()
                        .map(Dish::getId)
                        .toList()
        );
    }

    public Dish reviseDishDraft(
            final DishId dishId,
            final String name,
            final String description,
            final String imageUrl,
            final Money price
    ) {
        var dish = findDishById(dishId);
        dish.reviseDraft(
                name,
                description,
                imageUrl,
                price
        );
        return dish;
    }

    public Dish markDishOutOfStock(
            final DishId dishId,
            final boolean outOfStock) {
        var dish = findDishById(dishId);
        dish.markOutOfStock(outOfStock);
        return dish;
    }

    // Methods

    private void validatePublishedDishLimit() {
        long publishedCount = getPublishedDishCount();
        if (publishedCount >= MAX_PUBLISHED_DISHES) {
            throw new IllegalStateException("Cannot publish more than " + MAX_PUBLISHED_DISHES + " dishes.");
        }
    }

    public List<Dish> findDishesByIds(List<DishId> list) {
        return menu.stream()
                .filter(dish -> list.contains(dish.getId()))
                .toList();
    }
}
