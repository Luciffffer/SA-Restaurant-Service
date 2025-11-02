package be.kdg.sa.restaurantservice.application.restaurant;

import be.kdg.sa.restaurantservice.api.restaurant.dto.AddDishDto;
import be.kdg.sa.restaurantservice.api.restaurant.dto.RestaurantDto;
import be.kdg.sa.restaurantservice.api.restaurant.dto.TimeSlotDto;
import be.kdg.sa.restaurantservice.domain.exceptions.OwnerAlreadyHasRestaurantException;
import be.kdg.sa.restaurantservice.domain.exceptions.UnauthorizedException;
import be.kdg.sa.restaurantservice.api.security.AuthenticatedUserProvider;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private final PublishedDishPolicy publishedDishPolicy;
    private static final Logger log = LoggerFactory.getLogger(RestaurantService.class);


    public RestaurantService(
            RestaurantRepository restaurants,
            DomainEventPublisher domainEventPublisher,
            PublishedDishPolicy publishedDishPolicy) {
        this.restaurants = restaurants;
        this.domainEventPublisher = domainEventPublisher;
        this.publishedDishPolicy = publishedDishPolicy;
    }

    // GET

    public List<Restaurant> getAll() {
        log.debug("Fetching all restaurants");
        var allRestaurants = restaurants.findAll();
        log.info("Fetched {} restaurants", allRestaurants.size());
        return allRestaurants;
    }

    public Restaurant getById(RestaurantId id) {
        log.debug("Retrieving restaurant with id {}", id);
        var restaurant = restaurants.findById(id)
                .orElseThrow(() -> {
                    log.warn("Restaurant with id {} not found", id);
                    return new NotFoundException("Restaurant with id " + id.value() + " not found");
                });
        log.info("Successfully retrieved restaurant {}: {}", id, restaurant.getInfo().name());
        return restaurant;
    }

    // ADD


    public Restaurant add(
            final RestaurantDto restaurantDto,
            final OwnerId ownerId
    ) {
        log.debug("Adding restaurant {}", restaurantDto);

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
        log.info("Added restaurant {}: {}", restaurant.getId(), restaurant.getInfo().name());
        return restaurant;
    }

    private void ensureOwnerHasNoRestaurant(OwnerId ownerId) {
        log.debug("Checking if owner {} already has a restaurant", ownerId);
        if (restaurants.existsByOwnerId(ownerId)) {
            log.warn("Owner {} already has a restaurant {}", ownerId, ownerId.value());
            throw new OwnerAlreadyHasRestaurantException("Owner already has a restaurant");
        }
        log.info("Successfully verified that owner {} has no restaurant", ownerId);
    }

    public Dish addDish(
            final RestaurantId restaurantId,
            final OwnerId ownerId,
            final AddDishDto dishDto
    ) {
        log.debug("Adding dish {}", dishDto);
        verifyOwnership(restaurantId, ownerId);
        var restaurant = getById(restaurantId);

        var dish = restaurant.addDish(
                dishDto.name(),
                dishDto.description(),
                dishDto.imageUrl(),
                new Money(BigDecimal.valueOf(dishDto.price()))
        );
        restaurants.save(restaurant);
        log.info("Added dish {} to restaurant {}", dish.getId(), restaurantId);
        return dish;
    }

    // UPDATE

    public Restaurant overrideToOpen(final RestaurantId restaurantId, final OwnerId ownerId) {
        log.debug("Overriding restaurant {} to open", restaurantId);
        verifyOwnership(restaurantId, ownerId);
        var restaurant = getById(restaurantId);
        restaurant.overrideToOpen();
        restaurants.save(restaurant);
        log.info("Overridden restaurant {} to open", restaurantId);
        return restaurant;
    }

    public Restaurant overrideToClose(final RestaurantId restaurantId, final OwnerId ownerId) {
        log.debug("Overriding restaurant {} to close", restaurantId);
        verifyOwnership(restaurantId, ownerId);
        var restaurant = getById(restaurantId);
        restaurant.overrideToClosed();
        restaurants.save(restaurant);
        log.info("Overridden restaurant {} to close", restaurantId);
        return restaurant;
    }

    public Restaurant resetManualOverride(final RestaurantId restaurantId, final OwnerId ownerId) {
        log.debug("Resetting manual override for restaurant {}", restaurantId);
        verifyOwnership(restaurantId, ownerId);
        var restaurant = getById(restaurantId);
        restaurant.resetManualOverride();
        restaurants.save(restaurant);
        log.info("Reset manual override for restaurant {}", restaurantId);
        return restaurant;
    }

    public Dish reviseDishDraft(
            final RestaurantId restaurantId,
            final DishId dishId,
            final OwnerId ownerId,
            final AddDishDto dishDto
    ) {
        log.debug("Revising draft for dish {} in restaurant {}", dishId, restaurantId);
        verifyOwnership(restaurantId, ownerId);
        var restaurant = getById(restaurantId);
        var dish = restaurant.reviseDishDraft(
                dishId,
                dishDto.name(),
                dishDto.description(),
                dishDto.imageUrl(),
                new Money(BigDecimal.valueOf(dishDto.price()))
        );
        restaurants.save(restaurant);
        log.info("Revised draft for dish {} in restaurant {}", dishId, restaurantId);
        return dish;
    }

    public Dish publishDish(
            final RestaurantId restaurantId,
            final DishId dishId,
            final OwnerId ownerId
    ) {
        log.debug("Publishing dish {} in restaurant {}", dishId, restaurantId);
        verifyOwnership(restaurantId, ownerId);
        var restaurant = getById(restaurantId);
        var dish = restaurant.publishDish(dishId, publishedDishPolicy);
        domainEventPublisher.publishEvents(restaurant);
        restaurants.save(restaurant);
        log.info("Published dish {} in restaurant {}", dishId, restaurantId);
        return dish;
    }

    public Dish unpublishDish(
            final RestaurantId restaurantId,
            final DishId dishId,
            final OwnerId ownerId
    ) {
        log.debug("Unpublishing dish {} in restaurant {}", dishId, restaurantId);
        verifyOwnership(restaurantId, ownerId);
        var restaurant = getById(restaurantId);
        var dish = restaurant.unpublishDish(dishId);
        restaurants.save(restaurant);
        log.info("Unpublished dish {} in restaurant {}", dishId, restaurantId);
        return dish;
    }

    public Restaurant publishAllDishes(
            final RestaurantId restaurantId,
            final OwnerId ownerId
    ) {
        log.debug("Publishing all dishes in restaurant {}", restaurantId);
        verifyOwnership(restaurantId, ownerId);
        var restaurant = getById(restaurantId);
        restaurant.publishAllDishes(publishedDishPolicy);
        domainEventPublisher.publishEvents(restaurant);
        restaurants.save(restaurant);
        log.info("Published all dishes in restaurant {}", restaurantId);
        return restaurant;
    }

    public Dish markDishOutOfStock(
            final RestaurantId restaurantId,
            final DishId dishId,
            final OwnerId ownerId,
            final boolean outOfStock
    ) {
        log.debug("Marking dish {} in restaurant {} as out of stock: {}", dishId, restaurantId, outOfStock);
        verifyOwnership(restaurantId, ownerId);
        var restaurant = getById(restaurantId);
        var dish = restaurant.markDishOutOfStock(dishId, outOfStock);
        restaurants.save(restaurant);
        log.info("Marked dish {} in restaurant {} as out of stock: {}", dishId, restaurantId, outOfStock);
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

    private void verifyOwnership(final RestaurantId restaurantId, final OwnerId ownerId) {
        log.debug("Verifying ownership for restaurant {}", restaurantId);
        if (!isOwnerOfRestaurant(ownerId, restaurantId)) {
            log.warn("Owner {} is not owner of restaurant {}", ownerId, restaurantId);
            throw new UnauthorizedException("User not owner of this restaurant");
        }
        log.info("Verified that owner {} is owner of restaurant {}", ownerId, restaurantId);
    }

    public boolean isOwnerOfRestaurant(final OwnerId ownerId, final RestaurantId restaurantId) {
        return restaurants.isOwnerOfRestaurant(ownerId, restaurantId);
    }
}
