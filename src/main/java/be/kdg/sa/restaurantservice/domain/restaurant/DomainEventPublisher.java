package be.kdg.sa.restaurantservice.domain.restaurant;

import be.kdg.sa.restaurantservice.domain.DomainEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class DomainEventPublisher {

    private final ApplicationEventPublisher publisher;

    public DomainEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishEvents(Restaurant restaurant) {
        restaurant.getDomainEvents().forEach(this::publishEvent);
        restaurant.clearDomainEvents();
    }

    private void publishEvent(DomainEvent domainEvent) {
        publisher.publishEvent(domainEvent);
    }

}
