package be.kdg.sa.restaurantservice.domain.publicationschedule;

import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record PublicationScheduleId(
        UUID value
) {
    public PublicationScheduleId {
        Assert.notNull(value, "PublicationScheduleId must not be null");
    }

    public static PublicationScheduleId create() {
        return new PublicationScheduleId(UUID.randomUUID());
    }
}
