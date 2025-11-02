package be.kdg.sa.restaurantservice.application.publicationschedule;

import be.kdg.sa.restaurantservice.api.publicationschedule.dto.PublicationScheduleDto;
import be.kdg.sa.restaurantservice.application.restaurant.RestaurantService;
import be.kdg.sa.restaurantservice.domain.exceptions.NotFoundException;
import be.kdg.sa.restaurantservice.domain.exceptions.UnauthorizedException;
import be.kdg.sa.restaurantservice.domain.owner.OwnerId;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationSchedule;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationScheduleDomainService;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationScheduleId;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationScheduleRepository;
import be.kdg.sa.restaurantservice.domain.restaurant.Restaurant;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PublicationScheduleService {

    private final PublicationScheduleRepository publicationSchedules;
    private final RestaurantRepository restaurants;
    private final RestaurantService restaurantService;
    private final PublicationScheduleDomainService publicationScheduleDomainService;
    private static final Logger log = LoggerFactory.getLogger(PublicationScheduleService.class);


    public PublicationScheduleService(
            PublicationScheduleRepository publicationSchedules,
            RestaurantRepository restaurants, RestaurantService restaurantService,
            PublicationScheduleDomainService publicationScheduleDomainService
    ) {
        this.publicationSchedules = publicationSchedules;
        this.restaurants = restaurants;
        this.restaurantService = restaurantService;
        this.publicationScheduleDomainService = publicationScheduleDomainService;
    }

    // GET

    public List<PublicationSchedule> getAll(RestaurantId restaurantId, OwnerId ownerId) {
        log.debug("Fetching publication schedules for restaurant {} and owner {}", restaurantId, ownerId);
        verifyOwnership(restaurantId, ownerId);

        // Ensure restaurant exists
        findRestaurantById(restaurantId);

        var schedules = publicationSchedules.findAllByRestaurantId(restaurantId);
        log.info("Fetched {} publication schedules for restaurant {} and owner {}",
                schedules.size(), restaurantId, ownerId);

        return schedules;
    }

    // ADD

    public PublicationSchedule add(
            RestaurantId restaurantId, OwnerId ownerId,
            PublicationScheduleDto publicationScheduleDto
    ) {
        log.debug("Adding publication schedule for restaurant {} and owner {}", restaurantId, ownerId);
        verifyOwnership(restaurantId, ownerId);

        var restaurant = findRestaurantById(restaurantId);

        var dishIds = publicationScheduleDto.dishIds().stream().map(DishId::new).toList();

        var existingSchedules = publicationSchedules.findPendingSchedulesByRestaurantId(restaurantId);

        publicationScheduleDomainService.validateDishesSchedulable(restaurant, dishIds);
        publicationScheduleDomainService.validateDishLimit(restaurant, dishIds, existingSchedules);
        var updatedSchedules = publicationScheduleDomainService.prepareScheduleUpdates(dishIds, existingSchedules);

        handleScheduleUpdates(updatedSchedules);


        var newSchedule = new PublicationSchedule(
                PublicationScheduleId.create(),
                restaurantId,
                dishIds,
                publicationScheduleDto.publishAt()
        );

        publicationSchedules.save(newSchedule);
        log.info("Added publication schedule {} for restaurant {} and owner {}",
                newSchedule.getId(), restaurantId, ownerId);
        return newSchedule;
    }

    private void handleScheduleUpdates(List<PublicationSchedule> schedules) {
        for (var schedule : schedules) {
            if (schedule.isEmpty()) {
                log.debug("Deleting empty publication schedule {} for restaurant {}",
                        schedule.getId(), schedule.getRestaurantId());
                publicationSchedules.delete(schedule);
            } else {
                log.debug("Updating publication schedule {} for restaurant {}",
                        schedule.getId(), schedule.getRestaurantId());
                publicationSchedules.save(schedule);
            }
        }
    }

    private void verifyOwnership(RestaurantId restaurantId, OwnerId ownerId) {
        log.debug("Verifying ownership for restaurant {} and owner {}", restaurantId, ownerId);
        if (!restaurantService.isOwnerOfRestaurant(ownerId, restaurantId)) {
            log.warn("Owner {} is not owner of restaurant {}", ownerId, restaurantId);
            throw new UnauthorizedException("User not owner of this restaurant");
        }
        log.info("Verified that owner {} is owner of restaurant {}", ownerId, restaurantId);
    }

    private Restaurant findRestaurantById(RestaurantId restaurantId) {
        return restaurants.findById(restaurantId)
                .orElseThrow(() -> {
                    log.warn("Restaurant with id {} not found", restaurantId);
                    return new NotFoundException("Restaurant with id " + restaurantId.value() + " not found");
                });
    }
}
