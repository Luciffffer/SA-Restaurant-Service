package be.kdg.sa.restaurantservice.api.publicationservice;

import be.kdg.sa.restaurantservice.api.publicationservice.dto.PublicationScheduleDto;
import be.kdg.sa.restaurantservice.application.publicationschedule.PublicationScheduleService;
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
@RequestMapping("/api/secured/restaurants/{restaurantId}/publication-schedules")
public class SecuredPublicationScheduleRestController {

    private final PublicationScheduleService publicationSchedules;

    public SecuredPublicationScheduleRestController(PublicationScheduleService publicationSchedules) {
        this.publicationSchedules = publicationSchedules;
    }

    @PostMapping
    @PreAuthorize("hasRole('owner')")
    public ResponseEntity<PublicationScheduleDto> add(
            @PathVariable("restaurantId") UUID restaurantId,
            @Valid @RequestBody PublicationScheduleDto dto
    ) {
        var schedule = publicationSchedules.add(
                new RestaurantId(restaurantId),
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
                new RestaurantId(restaurantId)
        );

        return ResponseEntity.ok(
                schedules.stream()
                        .map(PublicationScheduleDto::from)
                        .toList()
        );
    }

}
