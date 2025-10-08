package be.kdg.sa.restaurantservice.infrastructure.persistence.order.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface JpaRestaurantOrderRepository extends JpaRepository<JpaRestaurantOrderEntity, UUID> {

    @Query("SELECT o FROM JpaRestaurantOrderEntity o WHERE o.restaurantId = :restaurantId")
    List<JpaRestaurantOrderEntity> findByRestaurantId(@Param("restaurantId") UUID restaurantId);

}
