package be.kdg.sa.restaurantservice.infrastructure.messaging.publishers;

import be.kdg.sa.restaurantservice.application.order.applicationevents.OrderAcceptedApplicationEvent;

public interface OrderMessageEventPublisher {
    void publishOrderAcceptedApplicationEvent(OrderAcceptedApplicationEvent event);
}
