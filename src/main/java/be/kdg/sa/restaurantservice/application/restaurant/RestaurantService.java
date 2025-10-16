package be.kdg.sa.restaurantservice.application.restaurant;

import be.kdg.sa.restaurantservice.api.restaurant.dto.AddDishDto;
import be.kdg.sa.restaurantservice.api.restaurant.dto.RestaurantDto;
import be.kdg.sa.restaurantservice.api.restaurant.dto.TimeSlotDto;
import be.kdg.sa.restaurantservice.application.security.SecurityService;
import be.kdg.sa.restaurantservice.domain.DomainEventPublisher;
import be.kdg.sa.restaurantservice.domain.restaurant.Address;
import be.kdg.sa.restaurantservice.domain.exceptions.NotFoundException;
import be.kdg.sa.restaurantservice.domain.restaurant.*;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.Dish;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.Money;
import be.kdg.sa.restaurantservice.domain.restaurant.schedule.WeeklySchedule;
import be.kdg.sa.restaurantservice.domain.restaurant.schedule.WeeklyScheduleBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class RestaurantService {

    private final RestaurantRepository restaurants;
    private final DomainEventPublisher domainEventPublisher;
    private final SecurityService securityService;

    public RestaurantService(
            RestaurantRepository restaurants,
            DomainEventPublisher domainEventPublisher,
            SecurityService securityService
    ) {
        this.restaurants = restaurants;
        this.domainEventPublisher = domainEventPublisher;
        this.securityService = securityService;
    }

    // GET

    public List<Restaurant> getAll() {
        return restaurants.findAll();
    }

    public Restaurant getById(RestaurantId id) {
        return restaurants.findById(id)
                .orElseThrow(() -> new NotFoundException("Restaurant with id " + id.value() + " not found"));
    }

    // ADD

    public Restaurant add(
            final RestaurantDto restaurantDto
    ) {
        var address = new Address(
                restaurantDto.address().street(),
                restaurantDto.address().number(),
                restaurantDto.address().city(),
                restaurantDto.address().postalCode(),
                restaurantDto.address().country()
        );

        var info = new RestaurantInfo.Builder()
                .setName(restaurantDto.name())
                .setContactEmail(restaurantDto.contactEmail())
                .setLogoUrl(restaurantDto.logoUrl())
                .setType(restaurantDto.type())
                .setAddress(address)
                .setCoverImageUrl(restaurantDto.coverImageUrl())
                .build();

        var schedule = convertSchedule(restaurantDto.schedule());

        final var restaurant = new Restaurant(
                RestaurantId.create(),
                info,
                schedule
        );

        restaurants.save(restaurant);
        return restaurant;
    }

    public Dish addDish(
            final UUID restaurantId,
            final AddDishDto dishDto
    ) {
        var restaurant = getById(new RestaurantId(restaurantId));
        var dish = restaurant.addDish(
                dishDto.name(),
                dishDto.description(),
                dishDto.imageUrl(),
                new Money(BigDecimal.valueOf(dishDto.price()))
        );
        restaurants.save(restaurant);
        return dish;
    }

    // UPDATE

    public Restaurant overrideToOpen(final RestaurantId id) {
        var restaurant = getById(id);
        restaurant.overrideToOpen();
        restaurants.save(restaurant);
        return restaurant;
    }

    public Restaurant overrideToClose(final RestaurantId id) {
        var restaurant = getById(id);
        restaurant.overrideToClosed();
        restaurants.save(restaurant);
        return restaurant;
    }

    public Restaurant resetManualOverride(final RestaurantId id) {
        var restaurant = getById(id);
        restaurant.resetManualOverride();
        restaurants.save(restaurant);
        return restaurant;
    }

    public Dish reviseDishDraft(
            final UUID restaurantId,
            final UUID dishId,
            final AddDishDto dishDto
    ) {
        var restaurant = getById(new RestaurantId(restaurantId));
        var dish = restaurant.reviseDishDraft(
                new DishId(dishId),
                dishDto.name(),
                dishDto.description(),
                dishDto.imageUrl(),
                new Money(BigDecimal.valueOf(dishDto.price()))
        );
        restaurants.save(restaurant);
        return dish;
    }

    public Dish publishDish(
            final UUID restaurantId,
            final UUID dishId
    ) {
        var restaurant = getById(new RestaurantId(restaurantId));
        var dish = restaurant.publishDish(new DishId(dishId));
        domainEventPublisher.publishEvents(restaurant);
        restaurants.save(restaurant);
        return dish;
    }

    public Dish unpublishDish(
            final UUID restaurantId,
            final UUID dishId
    ) {
        var restaurant = getById(new RestaurantId(restaurantId));
        var dish = restaurant.unpublishDish(new DishId(dishId));
        restaurants.save(restaurant);
        return dish;
    }

    public Restaurant publishAllDishes(
            final UUID restaurantId
    ) {
        var restaurant = getById(new RestaurantId(restaurantId));
        restaurant.publishAllDishes();
        domainEventPublisher.publishEvents(restaurant);
        restaurants.save(restaurant);
        return restaurant;
    }

    public Dish markDishOutOfStock(
            final UUID restaurantId,
            final UUID dishId,
            final boolean outOfStock
    ) {
        var restaurant = getById(new RestaurantId(restaurantId));
        var dish = restaurant.markDishOutOfStock(
                new DishId(dishId),
                outOfStock
        );
        restaurants.save(restaurant);
        return dish;
    }

    // HELPERS

    private WeeklySchedule convertSchedule(Map<DayOfWeek, List<TimeSlotDto>> schedule) {
        var builder = WeeklyScheduleBuilder.start();

        for (DayOfWeek day : DayOfWeek.values()) {
            builder.day(day);

            var timeSlots = schedule.get(day);

            if (timeSlots == null || timeSlots.isEmpty()) {
                builder.closed();
                continue;
            }

            for (TimeSlotDto timeSlotDto : timeSlots) {
                String openTime = timeSlotDto.open();
                String closeTime = timeSlotDto.close();

                int openHour = Integer.parseInt(openTime.substring(0, 2));
                int openMinute = Integer.parseInt(openTime.substring(3, 5));
                int closeHour = Integer.parseInt(closeTime.substring(0, 2));
                int closeMinute = Integer.parseInt(closeTime.substring(3, 4));

                builder.open(openHour, openMinute, closeHour, closeMinute);
            }
        }

        return builder.build();
    }
}
