package be.kdg.sa.restaurantservice.infrastructure.messaging.publishers;

import be.kdg.sa.restaurantservice.application.order.applicationevents.OrderAcceptedApplicationEvent;
import be.kdg.sa.restaurantservice.domain.order.events.OrderPreparingEvent;
import be.kdg.sa.restaurantservice.domain.order.events.OrderReadyForPickupEvent;
import be.kdg.sa.restaurantservice.domain.order.events.OrderRejectedEvent;
import be.kdg.sa.restaurantservice.infrastructure.messaging.RabbitMQTopology;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// Infrastructure because all it does is conversion of domain events to messages
// and sending them to the message broker

@Component
public class RabbitMQOrderEventEventPublisher implements OrderMessageEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private static final Logger logger = LoggerFactory.getLogger(RabbitMQOrderEventEventPublisher.class);

    public RabbitMQOrderEventEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    // Application event publishers

    @Override
    public void publishOrderAcceptedApplicationEvent(OrderAcceptedApplicationEvent event) {
        logger.info("Order Accepted Event domain event received, publishing message to RabbitMQ: {}", event);

        rabbitTemplate.convertAndSend(
                RabbitMQTopology.RESTAURANT_EXCHANGE_NAME,
                "order.accepted",
                event
        );
    }

    // Domain event listeners

    @EventListener
    public void handleOrderRejectedEvent(OrderRejectedEvent event) {
        logger.info("Order Rejected Event domain event received, publishing message to RabbitMQ: {}", event);

        rabbitTemplate.convertAndSend(
                RabbitMQTopology.RESTAURANT_EXCHANGE_NAME,
                "order.rejected",
                event
        );
    }

    @EventListener
    public void handleOrderPreparingEvent(OrderPreparingEvent event) {
        logger.info("Order Preparing Event domain event received, publishing message to RabbitMQ: {}", event);

        rabbitTemplate.convertAndSend(
                RabbitMQTopology.RESTAURANT_EXCHANGE_NAME,
                "order.preparing",
                event
        );
    }

    @EventListener
    public void handleOrderReadyForPickupEvent(OrderReadyForPickupEvent event) {
        logger.info("Order Ready For Pickup Event domain event received, publishing message to RabbitMQ: {}", event);

        rabbitTemplate.convertAndSend(
                RabbitMQTopology.RESTAURANT_EXCHANGE_NAME,
                "order.ready-for-pickup",
                event
        );
    }

}
