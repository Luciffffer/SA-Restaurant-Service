package be.kdg.sa.restaurantservice.application.publicationschedule;

import be.kdg.sa.restaurantservice.api.publicationschedule.dto.PublicationScheduleDto;
import be.kdg.sa.restaurantservice.application.restaurant.RestaurantService;
import be.kdg.sa.restaurantservice.application.security.SecurityService;
import be.kdg.sa.restaurantservice.domain.exceptions.NotFoundException;
import be.kdg.sa.restaurantservice.domain.exceptions.UnauthorizedException;
import be.kdg.sa.restaurantservice.domain.owner.OwnerId;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationSchedule;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationScheduleDomainService;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationScheduleId;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationScheduleRepository;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantRepository;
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
    private final SecurityService securityService;

    public PublicationScheduleService(
            PublicationScheduleRepository publicationSchedules,
            RestaurantRepository restaurants, RestaurantService restaurantService,
            PublicationScheduleDomainService publicationScheduleDomainService, SecurityService securityService
    ) {
        this.publicationSchedules = publicationSchedules;
        this.restaurants = restaurants;
        this.restaurantService = restaurantService;
        this.publicationScheduleDomainService = publicationScheduleDomainService;
        this.securityService = securityService;
    }

    // GET

    public java.util.List<PublicationSchedule> getAll(RestaurantId restaurantId) {
        verifyOwnership(restaurantId);
        var restaurant = restaurants.findById(restaurantId)
                .orElseThrow(() -> new NotFoundException("Restaurant with id " + restaurantId.value() + " not found"));
        return publicationSchedules.findAllByRestaurantId(restaurantId);
    }

    // ADD

    public PublicationSchedule add(
            RestaurantId restaurantId,
            PublicationScheduleDto publicationScheduleDto
    ) {
        verifyOwnership(restaurantId);
        var restaurant = restaurants.findById(restaurantId)
                .orElseThrow(() -> new NotFoundException("Restaurant with id " + restaurantId.value() + " not found"));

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
        return newSchedule;
    }

    private void handleScheduleUpdates(List<PublicationSchedule> schedules) {
        for (var schedule : schedules) {
            if (schedule.isEmpty()) {
                publicationSchedules.delete(schedule);
            } else {
                publicationSchedules.save(schedule);
            }
        }
    }

    private void verifyOwnership(RestaurantId restaurantId) {
        // This is the owner (user) that comes out of the security context
        OwnerId currentOwnerId = new OwnerId(securityService.getUserId());

        if (!restaurantService.isOwnerOfRestaurant(currentOwnerId, restaurantId)) {
            throw new UnauthorizedException("User not owner of this restaurant");
        }
    }

}
