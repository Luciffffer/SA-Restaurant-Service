package be.kdg.sa.restaurantservice.infrastructure.messaging.publishers;

import be.kdg.sa.restaurantservice.domain.order.events.OrderAcceptedEvent;
import be.kdg.sa.restaurantservice.domain.order.events.OrderDeclinedEvent;
import be.kdg.sa.restaurantservice.infrastructure.messaging.RabbitMQTopology;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// Infrastructure because all it does is conversion of domain events to messages
// and sending them to the message broker

@Component
public class OrderEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private static final Logger logger = LoggerFactory.getLogger(OrderEventPublisher.class);

    public OrderEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @EventListener
    public void handleOrderAcceptedEvent(OrderAcceptedEvent event) {
        logger.info("Order Accepted Event domain event received, publishing message to RabbitMQ: {}", event);

        rabbitTemplate.convertAndSend(
                RabbitMQTopology.RESTAURANT_EXCHANGE_NAME,
                "order.accepted",
                event
        );
    }

    @EventListener
    public void handleOrderDeclinedEvent(OrderDeclinedEvent event) {
        logger.info("Order Declined Event domain event received, publishing message to RabbitMQ: {}", event);

        rabbitTemplate.convertAndSend(
                RabbitMQTopology.RESTAURANT_EXCHANGE_NAME,
                "order.declined",
                event
        );
    }

}
