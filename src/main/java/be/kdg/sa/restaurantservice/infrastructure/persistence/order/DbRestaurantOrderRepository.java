package be.kdg.sa.restaurantservice.infrastructure.persistence.order;

import be.kdg.sa.restaurantservice.domain.order.OrderId;
import be.kdg.sa.restaurantservice.domain.order.RestaurantOrder;
import be.kdg.sa.restaurantservice.domain.order.RestaurantOrderRepository;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import be.kdg.sa.restaurantservice.infrastructure.persistence.order.jpa.JpaRestaurantOrderEntity;
import be.kdg.sa.restaurantservice.infrastructure.persistence.order.jpa.JpaRestaurantOrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbRestaurantOrderRepository implements RestaurantOrderRepository {

    private final JpaRestaurantOrderRepository jpaRestaurantOrderRepository;
    private static final Logger logger = LoggerFactory.getLogger(DbRestaurantOrderRepository.class);

    public DbRestaurantOrderRepository(
            JpaRestaurantOrderRepository jpaRestaurantOrderRepository
    ) {
        this.jpaRestaurantOrderRepository = jpaRestaurantOrderRepository;
    }

    // SELECT

    @Override
    public Optional<RestaurantOrder> findById(OrderId id) {
        try {
            logger.debug("Retrieving RestaurantOrder with id: {}", id.value());
            return jpaRestaurantOrderRepository.findById(id.value())
                    .map(JpaRestaurantOrderEntity::toDomain);
        } catch (Exception e) {
            logger.error("Error while retrieving RestaurantOrder with id: {}", id.value(), e);
            throw e;
        }
    }

    @Override
    public List<RestaurantOrder> findByRestaurantId(RestaurantId restaurantId) {
        try {
            logger.debug("Retrieving RestaurantOrders for restaurant id: {}", restaurantId.value());
            return jpaRestaurantOrderRepository.findByRestaurantId(restaurantId.value()).stream()
                    .map(JpaRestaurantOrderEntity::toDomain)
                    .toList();
        } catch (Exception e) {
            logger.error("Error while retrieving RestaurantOrders for restaurant id: {}", restaurantId.value(), e);
            throw e;
        }
    }

    @Override
    public List<RestaurantOrder> findAll() {
        try {
            logger.debug("Retrieving all RestaurantOrders");
            return jpaRestaurantOrderRepository.findAll()
                    .stream()
                    .map(JpaRestaurantOrderEntity::toDomain)
                    .toList();
        } catch (Exception e) {
            logger.error("Error while retrieving all RestaurantOrders", e);
            throw e;
        }
    }

    // INSERT & UPDATE

    @Override
    public void save(RestaurantOrder order) {
        logger.debug("Saving RestaurantOrder: {}", order);
        try {
            jpaRestaurantOrderRepository.save(JpaRestaurantOrderEntity.fromDomain(order));
            logger.info("Saved RestaurantOrder with id: {}", order.getOrderId().value());
        } catch (Exception e) {
            logger.error("Error saving RestaurantOrder with id: {}", order.getOrderId().value(), e);
            throw e;
        }
    }

    // DELETE

    @Override
    public void delete(RestaurantOrder order) {
        logger.debug("Deleting RestaurantOrder with id: {}", order.getOrderId().value());
        try {
            jpaRestaurantOrderRepository.delete(JpaRestaurantOrderEntity.fromDomain(order));
            logger.info("Deleted RestaurantOrder with id: {}", order.getOrderId().value());
        } catch (Exception e) {
            logger.error("Error deleting RestaurantOrder with id: {}", order.getOrderId().value(), e);
            throw e;
        }
    }
}
