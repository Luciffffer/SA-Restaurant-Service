package be.kdg.sa.restaurantservice.infrastructure.persistence.publicationschedule.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaPublicationScheduleRepository extends JpaRepository<JpaPublicationScheduleEntity, UUID> {

    @Query("SELECT s FROM JpaPublicationScheduleEntity s " +
            "JOIN FETCH s.dishIds " +
            "WHERE s.executed = false AND s.publishAt <= :now")
    List<JpaPublicationScheduleEntity> findDueSchedules(@Param("now") LocalDateTime now);

    @Query("SELECT s FROM JpaPublicationScheduleEntity s " +
            "WHERE s.executed = false AND :dishId MEMBER OF s.dishIds")
    Optional<JpaPublicationScheduleEntity> findActiveScheduleByDishId(@Param("dishId") UUID dishId);

    @Query("SELECT s FROM JpaPublicationScheduleEntity s " +
            "WHERE s.executed = false AND s.restaurantId = :restaurantId")
    List<JpaPublicationScheduleEntity> findPendingSchedulesByRestaurantId(
            @Param("restaurantId") UUID restaurantId
    );

    @Query("SELECT s FROM JpaPublicationScheduleEntity s " +
            "WHERE s.restaurantId = :restaurantId")
    List<JpaPublicationScheduleEntity> findAllByRestaurantId(
            @Param("restaurantId") UUID restaurantId
    );
}
