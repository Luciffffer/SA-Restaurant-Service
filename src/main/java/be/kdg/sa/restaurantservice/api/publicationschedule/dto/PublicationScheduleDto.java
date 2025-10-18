package be.kdg.sa.restaurantservice.api.publicationschedule.dto;

import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationSchedule;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PublicationScheduleDto(
        UUID id,

        UUID restaurantId,

        @NotNull(message = "Dish IDs must not be null")
        @Size(min = 1, message = "At least one dish ID must be provided")
        List<UUID> dishIds,

        @NotNull(message = "Publish date and time must not be null")
        @Future(message = "Publish date and time must be in the future")
        LocalDateTime publishAt,

        boolean isCancelled,

        boolean isExecuted,

        String cancellationReason

) {
    public static PublicationScheduleDto from(PublicationSchedule publicationSchedule) {
        return new PublicationScheduleDto(
                publicationSchedule.getId().value(),
                publicationSchedule.getRestaurantId().value(),
                publicationSchedule.getDishIds().stream().map(dishId -> dishId.value()).toList(),
                publicationSchedule.getPublishAt(),
                publicationSchedule.isCancelled(),
                publicationSchedule.isExecuted(),
                publicationSchedule.getCancellationReason()
        );
    }
}
