package be.kdg.sa.restaurantservice.application.restaurant;

import be.kdg.sa.restaurantservice.api.restaurant.dto.AddDishDto;
import be.kdg.sa.restaurantservice.api.restaurant.dto.RestaurantDto;
import be.kdg.sa.restaurantservice.api.restaurant.dto.TimeSlotDto;
import be.kdg.sa.restaurantservice.domain.exceptions.OwnerAlreadyHasRestaurantException;
import be.kdg.sa.restaurantservice.domain.exceptions.UnauthorizedException;
import be.kdg.sa.restaurantservice.application.security.SecurityService;
import be.kdg.sa.restaurantservice.domain.DomainEventPublisher;
import be.kdg.sa.restaurantservice.domain.owner.OwnerId;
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

        OwnerId ownerId = new OwnerId(securityService.getUserId());

        ensureOwnerHasNoRestaurant(ownerId);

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
                schedule,
                ownerId
        );

        restaurants.save(restaurant);
        return restaurant;
    }

    private void ensureOwnerHasNoRestaurant(OwnerId ownerId) {
        if (restaurants.existsByOwnerId(ownerId)) {
            throw new OwnerAlreadyHasRestaurantException("Owner already has a restaurant");
        }
    }

    public Dish addDish(
            final RestaurantId restaurantId,
            final AddDishDto dishDto
    ) {
        verifyOwnership(restaurantId);
        var restaurant = getById(restaurantId);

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
        verifyOwnership(id);
        var restaurant = getById(id);
        restaurant.overrideToOpen();
        restaurants.save(restaurant);
        return restaurant;
    }

    public Restaurant overrideToClose(final RestaurantId id) {
        verifyOwnership(id);
        var restaurant = getById(id);
        restaurant.overrideToClosed();
        restaurants.save(restaurant);
        return restaurant;
    }

    public Restaurant resetManualOverride(final RestaurantId id) {
        verifyOwnership(id);
        var restaurant = getById(id);
        restaurant.resetManualOverride();
        restaurants.save(restaurant);
        return restaurant;
    }

    public Dish reviseDishDraft(
            final RestaurantId restaurantId,
            final DishId dishId,
            final AddDishDto dishDto
    ) {
        verifyOwnership(restaurantId);
        var restaurant = getById(restaurantId);
        var dish = restaurant.reviseDishDraft(
                dishId,
                dishDto.name(),
                dishDto.description(),
                dishDto.imageUrl(),
                new Money(BigDecimal.valueOf(dishDto.price()))
        );
        restaurants.save(restaurant);
        return dish;
    }

    public Dish publishDish(
            final RestaurantId restaurantId,
            final DishId dishId
    ) {
        verifyOwnership(restaurantId);
        var restaurant = getById(restaurantId);
        var dish = restaurant.publishDish(dishId);
        domainEventPublisher.publishEvents(restaurant);
        restaurants.save(restaurant);
        return dish;
    }

    public Dish unpublishDish(
            final RestaurantId restaurantId,
            final DishId dishId
    ) {
        verifyOwnership(restaurantId);
        var restaurant = getById(restaurantId);
        var dish = restaurant.unpublishDish(dishId);
        restaurants.save(restaurant);
        return dish;
    }

    public Restaurant publishAllDishes(
            final RestaurantId restaurantId
    ) {
        verifyOwnership(restaurantId);
        var restaurant = getById(restaurantId);
        restaurant.publishAllDishes();
        domainEventPublisher.publishEvents(restaurant);
        restaurants.save(restaurant);
        return restaurant;
    }

    public Dish markDishOutOfStock(
            final RestaurantId restaurantId,
            final DishId dishId,
            final boolean outOfStock
    ) {
        verifyOwnership(restaurantId);
        var restaurant = getById(restaurantId);
        var dish = restaurant.markDishOutOfStock(dishId, outOfStock);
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

    private void verifyOwnership(RestaurantId restaurantId) {
        // This is the owner (user) that comes out of the security context
        OwnerId currentOwnerId = new OwnerId(securityService.getUserId());

        if (!isOwnerOfRestaurant(currentOwnerId, restaurantId)) {
            throw new UnauthorizedException("User not owner of this restaurant");
        }
    }

    public boolean isOwnerOfRestaurant(OwnerId ownerId, RestaurantId restaurantId) {
        return restaurants.isOwnerOfRestaurant(ownerId, restaurantId);
    }
}
