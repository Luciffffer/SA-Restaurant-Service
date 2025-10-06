package be.kdg.sa.restaurantservice.domain.publicationschedule;

import be.kdg.sa.restaurantservice.domain.EntityRepository;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PublicationScheduleRepository extends EntityRepository<PublicationSchedule, PublicationScheduleId> {
    List<PublicationSchedule> findDueSchedules(LocalDateTime now);
    Optional<PublicationSchedule> findActiveScheduleByDishId(DishId dishId);
    List<PublicationSchedule> findPendingSchedulesByRestaurantId(RestaurantId restaurantId);
    List<PublicationSchedule> findAllByRestaurantId(RestaurantId restaurantId);
}
