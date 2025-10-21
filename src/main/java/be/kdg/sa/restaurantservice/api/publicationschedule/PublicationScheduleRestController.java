package be.kdg.sa.restaurantservice.api.publicationschedule;

import be.kdg.sa.restaurantservice.api.publicationschedule.dto.PublicationScheduleDto;
import be.kdg.sa.restaurantservice.api.security.AuthenticatedUserProvider;
import be.kdg.sa.restaurantservice.application.publicationschedule.PublicationScheduleService;
import be.kdg.sa.restaurantservice.domain.owner.OwnerId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

// Although PublicationSchedule is a different aggregate than Restaurant, we nest the endpoints
// because PublicationSchedules are always linked to a Restaurant.

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/publication-schedules")
public class PublicationScheduleRestController {

    private final PublicationScheduleService publicationSchedules;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public PublicationScheduleRestController(PublicationScheduleService publicationSchedules, AuthenticatedUserProvider authenticatedUserProvider) {
        this.publicationSchedules = publicationSchedules;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @PostMapping
    @PreAuthorize("hasRole('owner')")
    public ResponseEntity<PublicationScheduleDto> add(
            @PathVariable("restaurantId") UUID restaurantId,
            @Valid @RequestBody PublicationScheduleDto dto
    ) {
        var schedule = publicationSchedules.add(
                new RestaurantId(restaurantId),
                new OwnerId(authenticatedUserProvider.getUserId()),
                dto
        );
        return ResponseEntity.ok(PublicationScheduleDto.from(schedule));
    }

    @GetMapping
    @PreAuthorize("hasRole('owner')")
    public ResponseEntity<List<PublicationScheduleDto>> getAll(
            @PathVariable("restaurantId") UUID restaurantId
    ) {
        var schedules = publicationSchedules.getAll(
                new RestaurantId(restaurantId),
                new OwnerId(authenticatedUserProvider.getUserId())
        );

        return ResponseEntity.ok(
                schedules.stream()
                        .map(PublicationScheduleDto::from)
                        .toList()
        );
    }

}
