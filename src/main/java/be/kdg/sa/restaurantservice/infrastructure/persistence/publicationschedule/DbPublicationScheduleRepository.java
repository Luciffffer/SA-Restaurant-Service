package be.kdg.sa.restaurantservice.infrastructure.persistence.publicationschedule;

import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationSchedule;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationScheduleId;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationScheduleRepository;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import be.kdg.sa.restaurantservice.infrastructure.persistence.publicationschedule.jpa.JpaPublicationScheduleEntity;
import be.kdg.sa.restaurantservice.infrastructure.persistence.publicationschedule.jpa.JpaPublicationScheduleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class DbPublicationScheduleRepository implements PublicationScheduleRepository {

    private final JpaPublicationScheduleRepository jpaPublicationScheduleRepository;
    private static final Logger logger = LoggerFactory.getLogger(DbPublicationScheduleRepository.class);

    public DbPublicationScheduleRepository(
            JpaPublicationScheduleRepository jpaPublicationScheduleRepository
    ) {
        this.jpaPublicationScheduleRepository = jpaPublicationScheduleRepository;
    }

    // SELECT

    @Override
    public Optional<PublicationSchedule> findById(PublicationScheduleId id) {
        try {
            logger.debug("Retrieving publication schedule with id: {}", id.value());
            return jpaPublicationScheduleRepository.findById(id.value())
                    .map(JpaPublicationScheduleEntity::toDomain);
        } catch (Exception e) {
            logger.error("Error retrieving publication schedule with id: {}", id.value(), e);
            throw e;
        }
    }

    @Override
    public List<PublicationSchedule> findAll() {
        try {
            logger.debug("Retrieving all publication schedules");
            return jpaPublicationScheduleRepository.findAll()
                    .stream()
                    .map(JpaPublicationScheduleEntity::toDomain)
                    .toList();
        } catch (Exception e) {
            logger.error("Error retrieving all publication schedules", e);
            throw e;
        }
    }

    @Override
    public List<PublicationSchedule> findDueSchedules(LocalDateTime now) {
        try {
            logger.debug("Retrieving due publication schedules at {}", now);
            return jpaPublicationScheduleRepository.findDueSchedules(now)
                    .stream()
                    .map(JpaPublicationScheduleEntity::toDomain)
                    .toList();
        } catch (Exception e) {
            logger.error("Error retrieving due publication schedules at {}", now, e);
            throw e;
        }
    }

    @Override
    public Optional<PublicationSchedule> findActiveScheduleByDishId(DishId dishId) {
        try {
            logger.debug("Retrieving active publication schedule for dish id: {}", dishId.value());
            return jpaPublicationScheduleRepository.findActiveScheduleByDishId(dishId.value())
                    .map(JpaPublicationScheduleEntity::toDomain);
        } catch (Exception e) {
            logger.error("Error retrieving active publication schedule for dish id: {}", dishId.value(), e);
            throw e;
        }
    }

    @Override
    public List<PublicationSchedule> findPendingSchedulesByRestaurantId(RestaurantId restaurantId) {
        try {
            logger.debug("Retrieving pending publication schedules for restaurant id: {}", restaurantId.value());
            return jpaPublicationScheduleRepository.findPendingSchedulesByRestaurantId(restaurantId.value())
                    .stream()
                    .map(JpaPublicationScheduleEntity::toDomain)
                    .toList();
        } catch (Exception e) {
            logger.error("Error retrieving pending publication schedules for restaurant id: {}", restaurantId.value(), e);
            throw e;
        }
    }

    @Override
    public List<PublicationSchedule> findAllByRestaurantId(RestaurantId restaurantId) {
        try {
            logger.debug("Retrieving all publication schedules for restaurant id: {}", restaurantId.value());
            return jpaPublicationScheduleRepository.findAllByRestaurantId(restaurantId.value())
                    .stream()
                    .map(JpaPublicationScheduleEntity::toDomain)
                    .toList();
        } catch (Exception e) {
            logger.error("Error retrieving all publication schedules for restaurant id: {}", restaurantId.value(), e);
            throw e;
        }
    }

    // INSERT / UPDATE

    @Override
    public void save(PublicationSchedule schedule) {
        logger.debug("Saving publicationSchedule with id: {}", schedule.getId().value());
        try {
            jpaPublicationScheduleRepository.save(JpaPublicationScheduleEntity.fromDomain(schedule));
            logger.info("Saved publicationSchedule with id: {}", schedule.getId().value());
        } catch (Exception ex) {
            logger.error("Error saving publicationSchedule with id: {}", schedule.getId().value(), ex);
            throw ex;
        }
    }

    // DELETE

    @Override
    public void delete(PublicationSchedule schedule) {
        logger.debug("Deleting publicationSchedule with id: {}", schedule.getId().value());
        try {
            jpaPublicationScheduleRepository.delete(JpaPublicationScheduleEntity.fromDomain(schedule));
            logger.info("Deleted publicationSchedule with id: {}", schedule.getId().value());
        } catch (Exception ex) {
            logger.error("Error deleting publicationSchedule with id: {}", schedule.getId().value(), ex);
            throw ex;
        }
    }
}
