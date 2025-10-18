package be.kdg.sa.restaurantservice.infrastructure.persistence.restaurant.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface JpaRestaurantRepository extends JpaRepository<JpaRestaurantEntity, UUID> {
    @Query("""
            SELECT CASE
                WHEN COUNT(r) > 0 THEN true
                ELSE false
            END
            FROM JpaRestaurantEntity r
            WHERE r.id = :restaurantId
              AND r.ownerId = :ownerId
            """)
    boolean isOwnerOfRestaurant(
            @Param("ownerId") UUID ownerId,
            @Param("restaurantId") UUID restaurantId
    );

    boolean existsByOwnerId(UUID value);
}
