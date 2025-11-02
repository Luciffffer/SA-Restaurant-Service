package be.kdg.sa.restaurantservice.infrastructure.persistence.restaurant;

import be.kdg.sa.restaurantservice.domain.owner.OwnerId;
import be.kdg.sa.restaurantservice.domain.restaurant.Restaurant;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantRepository;
import be.kdg.sa.restaurantservice.infrastructure.persistence.restaurant.jpa.JpaRestaurantEntity;
import be.kdg.sa.restaurantservice.infrastructure.persistence.restaurant.jpa.JpaRestaurantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbRestaurantRepository implements RestaurantRepository {

    private final JpaRestaurantRepository jpaRestaurantRepository;
    private static final Logger logger = LoggerFactory.getLogger(DbRestaurantRepository.class);

    public DbRestaurantRepository(
            JpaRestaurantRepository jpaRestaurantRepository
    ) {
        this.jpaRestaurantRepository = jpaRestaurantRepository;
    }

    // SELECT

    @Override
    public Optional<Restaurant> findById(RestaurantId id) {
        logger.debug("Retrieving restaurant with id: {}", id.value());
        try {
            return jpaRestaurantRepository.findById(id.value())
                    .map(JpaRestaurantEntity::toDomain);
        } catch (Exception e) {
            logger.error("Error while retrieving restaurant with id: {}", id.value(), e);
            throw e;
        }
    }

    @Override
    public List<Restaurant> findAll() {
        logger.debug("Retrieving all restaurants");
        try {
            return jpaRestaurantRepository.findAll()
                    .stream()
                    .map(JpaRestaurantEntity::toDomain)
                    .toList();
        } catch (Exception e) {
            logger.error("Error while retrieving all restaurants", e);
            throw e;
        }
    }

    // INSERT / UPDATE

    @Override
    public void save(Restaurant restaurant) {
        logger.debug("Saving restaurant with id: {}", restaurant.getId().value());
        try {
            jpaRestaurantRepository.save(JpaRestaurantEntity.fromDomain(restaurant));
            logger.info("Saved restaurant with id: {}", restaurant.getId().value());
        } catch (Exception ex) {
            logger.error("Error saving restaurant with id: {}", restaurant.getId().value(), ex);
            throw ex;
        }
    }

    // DELETE

    @Override
    public void delete(Restaurant restaurant) {
        logger.debug("Deleting restaurant with id: {}", restaurant.getId().value());
        try {
            jpaRestaurantRepository.delete(JpaRestaurantEntity.fromDomain(restaurant));
            logger.info("Deleted restaurant with id: {}", restaurant.getId().value());
        } catch (Exception ex) {
            logger.error("Database error while deleting restaurant with id: {}", restaurant.getId().value(), ex);
            throw ex;
        }
    }

    @Override
    public boolean isOwnerOfRestaurant(OwnerId ownerId, RestaurantId restaurantId) {
        return jpaRestaurantRepository.isOwnerOfRestaurant(ownerId.value(), restaurantId.value());
    }

    @Override
    public boolean existsByOwnerId(OwnerId ownerId) {
        return jpaRestaurantRepository.existsByOwnerId(ownerId.value());
    }
}
