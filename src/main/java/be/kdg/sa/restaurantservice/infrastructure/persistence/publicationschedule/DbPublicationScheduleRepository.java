package be.kdg.sa.restaurantservice.infrastructure.persistence.publicationschedule;

import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationSchedule;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationScheduleId;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationScheduleRepository;
import be.kdg.sa.restaurantservice.domain.restaurant.DishId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import be.kdg.sa.restaurantservice.infrastructure.persistence.publicationschedule.jpa.JpaPublicationScheduleEntity;
import be.kdg.sa.restaurantservice.infrastructure.persistence.publicationschedule.jpa.JpaPublicationScheduleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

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
        return jpaPublicationScheduleRepository.findById(id.value())
                .map(JpaPublicationScheduleEntity::toDomain);
    }

    @Override
    public List<PublicationSchedule> findAll() {
        return jpaPublicationScheduleRepository.findAll()
                .stream()
                .map(JpaPublicationScheduleEntity::toDomain)
                .toList();
    }

    @Override
    public List<PublicationSchedule> findDueSchedules(LocalDateTime now) {
        return jpaPublicationScheduleRepository.findDueSchedules(now)
                .stream()
                .map(JpaPublicationScheduleEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<PublicationSchedule> findActiveScheduleByDishId(DishId dishId) {
        return jpaPublicationScheduleRepository.findActiveScheduleByDishId(dishId.value())
                .map(JpaPublicationScheduleEntity::toDomain);
    }

    @Override
    public List<PublicationSchedule> findPendingSchedulesByRestaurantId(RestaurantId restaurantId) {
        return jpaPublicationScheduleRepository.findPendingSchedulesByRestaurantId(restaurantId.value())
                .stream()
                .map(JpaPublicationScheduleEntity::toDomain)
                .toList();
    }

    @Override
    public List<PublicationSchedule> findAllByRestaurantId(RestaurantId restaurantId) {
        return jpaPublicationScheduleRepository.findAllByRestaurantId(restaurantId.value())
                .stream()
                .map(JpaPublicationScheduleEntity::toDomain)
                .toList();
    }

    // INSERT / UPDATE

    @Override
    public void save(PublicationSchedule schedule) {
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
        try {
            jpaPublicationScheduleRepository.delete(JpaPublicationScheduleEntity.fromDomain(schedule));
            logger.info("Deleted publicationSchedule with id: {}", schedule.getId().value());
        } catch (Exception ex) {
            logger.error("Error deleting publicationSchedule with id: {}", schedule.getId().value(), ex);
            throw ex;
        }
    }

}
