package be.kdg.sa.restaurantservice.infrastructure.persistence.order;

import be.kdg.sa.restaurantservice.domain.DomainEventPublisher;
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
    private final DomainEventPublisher domainEventPublisher;
    private static final Logger logger = LoggerFactory.getLogger(DbRestaurantOrderRepository.class);

    public DbRestaurantOrderRepository(
            JpaRestaurantOrderRepository jpaRestaurantOrderRepository,
            DomainEventPublisher domainEventPublisher
    ) {
        this.jpaRestaurantOrderRepository = jpaRestaurantOrderRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    // SELECT

    @Override
    public Optional<RestaurantOrder> findById(OrderId id) {
        return jpaRestaurantOrderRepository.findById(id.value())
                .map(JpaRestaurantOrderEntity::toDomain);
    }

    @Override
    public List<RestaurantOrder> findByRestaurantId(RestaurantId restaurantId) {
        return jpaRestaurantOrderRepository.findByRestaurantId(restaurantId.value())
                .stream()
                .map(JpaRestaurantOrderEntity::toDomain)
                .toList();
    }

    @Override
    public List<RestaurantOrder> findAll() {
        return jpaRestaurantOrderRepository.findAll()
                .stream()
                .map(JpaRestaurantOrderEntity::toDomain)
                .toList();
    }

    // INSERT & UPDATE

    @Override
    public void save(RestaurantOrder order) {
        domainEventPublisher.publishEvents(order);
        jpaRestaurantOrderRepository.save(JpaRestaurantOrderEntity.fromDomain(order));
        logger.info("Saved RestaurantOrder with id: {}", order.getOrderId().value());
    }

    // DELETE

    @Override
    public void delete(RestaurantOrder order) {
        domainEventPublisher.publishEvents(order);
        jpaRestaurantOrderRepository.delete(JpaRestaurantOrderEntity.fromDomain(order));
        logger.info("Deleted RestaurantOrder with id: {}", order.getOrderId().value());
    }

}
