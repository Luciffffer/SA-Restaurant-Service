package be.kdg.sa.restaurantservice.infrastructure.messaging;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {

    public static final String RESTAURANT_EXCHANGE_NAME = "restaurant.events";
    public static final String ORDER_EXCHANGE_NAME = "order.events";
    public static final String RESTAURANT_ORDER_QUEUE = "restaurant.order";

    @Bean
    TopicExchange orderExchange() {
        return new TopicExchange(ORDER_EXCHANGE_NAME);
    }

    @Bean
    TopicExchange restaurantExchange() {
        return new TopicExchange(RESTAURANT_EXCHANGE_NAME);
    }

    @Bean
    Queue restaurantOrderQueue() {
        return QueueBuilder.nonDurable(RESTAURANT_ORDER_QUEUE).build();
    }

    @Bean
    Binding orderPlacedBinding() {
        return BindingBuilder.bind(restaurantOrderQueue()).to(orderExchange()).with("order.placed");
    }

}
