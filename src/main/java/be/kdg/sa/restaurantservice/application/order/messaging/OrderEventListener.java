package be.kdg.sa.restaurantservice.application.order.messaging;

import be.kdg.sa.restaurantservice.application.order.messaging.contracts.OrderCreatedEvent;
import be.kdg.sa.restaurantservice.config.RabbitMQTopology;
import be.kdg.sa.restaurantservice.domain.order.OrderId;
import be.kdg.sa.restaurantservice.domain.order.OrderLine;
import be.kdg.sa.restaurantservice.domain.order.RestaurantOrder;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import be.kdg.sa.restaurantservice.domain.restaurant.dish.DishId;
import be.kdg.sa.restaurantservice.infrastructure.persistence.order.DbRestaurantOrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventListener.class);

    private final DbRestaurantOrderRepository restaurantOrders;

    public OrderEventListener(DbRestaurantOrderRepository restaurantOrders) {
        this.restaurantOrders = restaurantOrders;
    }

    @RabbitListener(queues = RabbitMQTopology.RESTAURANT_ORDER_QUEUE)
    void onOrderCreated(OrderCreatedEvent event) {
        logger.info("Received OrderCreatedEvent: {}", event.orderId());

        var orderLines = event.orderLines().stream()
                .map(line -> new OrderLine(
                        new DishId(line.productId()),
                        line.quantity()
                ))
                .toList();

        var order = RestaurantOrder.create(
                new OrderId(event.orderId()),
                new RestaurantId(event.restaurantId()),
                orderLines
        );

        restaurantOrders.save(order);
    }

}
