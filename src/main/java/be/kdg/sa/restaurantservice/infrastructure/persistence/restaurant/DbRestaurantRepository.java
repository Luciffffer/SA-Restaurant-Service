package be.kdg.sa.restaurantservice.infrastructure.persistence.restaurant;

import be.kdg.sa.restaurantservice.domain.restaurant.DomainEventPublisher;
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
    private final DomainEventPublisher domainEventPublisher;
    private static final Logger logger = LoggerFactory.getLogger(DbRestaurantRepository.class);

    public DbRestaurantRepository(
            JpaRestaurantRepository jpaRestaurantRepository,
            DomainEventPublisher domainEventPublisher
    ) {
        this.jpaRestaurantRepository = jpaRestaurantRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    // SELECT

    @Override
    public Optional<Restaurant> findById(RestaurantId id) {
        return jpaRestaurantRepository.findById(id.value())
                .map(JpaRestaurantEntity::toDomain);
    }

    @Override
    public List<Restaurant> findAll() {
        return jpaRestaurantRepository.findAll()
                .stream()
                .map(JpaRestaurantEntity::toDomain)
                .toList();
    }

    // INSERT / UPDATE

    @Override
    public void save(Restaurant restaurant) {
        try {
            jpaRestaurantRepository.save(JpaRestaurantEntity.fromDomain(restaurant));
            domainEventPublisher.publishEvents(restaurant);
            logger.info("Saved restaurant with id: {}", restaurant.getId().value());
        } catch (Exception ex) {
            logger.error("Error saving restaurant with id: {}", restaurant.getId().value(), ex);
            throw ex;
        }
    }

    // DELETE

    @Override
    public void delete(Restaurant restaurant) {
        jpaRestaurantRepository.delete(JpaRestaurantEntity.fromDomain(restaurant));
    }
}
