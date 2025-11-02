package be.kdg.sa.restaurantservice.application.order;

import be.kdg.sa.restaurantservice.application.order.applicationevents.OrderAcceptedApplicationEvent;
import be.kdg.sa.restaurantservice.domain.exceptions.NotFoundException;
import be.kdg.sa.restaurantservice.domain.order.events.OrderAcceptedEvent;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantRepository;
import be.kdg.sa.restaurantservice.infrastructure.messaging.publishers.OrderMessageEventPublisher;
import be.kdg.sa.restaurantservice.infrastructure.messaging.publishers.RabbitMQOrderEventEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// Although predefined domain events get published automatically to RabbitMQ,
// sometimes you need application events that combine data from multiple sources.
// For this case, we create a domain event handler that listens to the domain event,
// fetches additional data, and then creates and publishes a composite application event.
// This has to happen in the application layer, as it involves multiple aggregates/repositories.

@Component
public class OrderEventHandler {
    private final RestaurantRepository restaurants;
    private final OrderMessageEventPublisher publisher;
    private final static Logger logger = LoggerFactory.getLogger(OrderEventHandler.class);

    public OrderEventHandler(
            RestaurantRepository restaurants,
            OrderMessageEventPublisher publisher
    ) {
        this.restaurants = restaurants;
        this.publisher = publisher;
    }

    @EventListener
    public void handleOrderAccepted(OrderAcceptedEvent event) {
        logger.debug("Order Accepted Event enricher received event: {}", event);

        var restaurant = restaurants.findById(new RestaurantId(event.getRestaurantId()))
                .orElseThrow(() -> new NotFoundException("Restaurant not found: " + event.getRestaurantId()));

        // Create composite application event
        var compositeEvent = new OrderAcceptedApplicationEvent(
                event.getOrderId(),
                event.getRestaurantId(),
                restaurant.getInfo().name(),
                restaurant.getInfo().address().street(),
                restaurant.getInfo().address().number(),
                restaurant.getInfo().address().postalCode(),
                restaurant.getInfo().address().city(),
                restaurant.getInfo().address().country()
        );

        publisher.publishOrderAcceptedApplicationEvent(compositeEvent);
        logger.info("Published OrderAcceptedApplicationEvent for order id: {}", event.getOrderId());
    }
}
