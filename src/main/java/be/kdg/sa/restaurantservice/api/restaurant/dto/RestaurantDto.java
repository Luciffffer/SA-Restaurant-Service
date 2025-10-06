package be.kdg.sa.restaurantservice.api.restaurant.dto;

import be.kdg.sa.restaurantservice.domain.restaurant.*;
import be.kdg.sa.restaurantservice.domain.restaurant.schedule.WeeklySchedule;
import jakarta.persistence.Enumerated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.DayOfWeek;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record RestaurantDto(
        UUID id,

        @NotBlank(message = "Name is required")
        String name,

        @Pattern(regexp = "^https?://.*", message = "Logo URL must be a valid HTTP/HTTPS URL")
        String logoUrl,

        @Pattern(regexp = "^https?://.*", message = "Cover image URL must be a valid HTTP/HTTPS URL")
        String coverImageUrl,

        @NotBlank(message = "Contact email is required")
        @Email(message = "Invalid email format")
        String contactEmail,

        @NotNull(message = "Type is required")
        RestaurantType type,

        String priceCategory,

        @NotNull(message = "Address is required")
        @Valid
        AddressDto address,

        boolean isOpen,

        ManualOperationState manualOperationState,

        @Valid
        Map<DayOfWeek, List<TimeSlotDto>> schedule
) {
    public static RestaurantDto from(
            final Restaurant restaurant,
            final PriceCategoryDomainService priceCategoryService
    ){
        return new RestaurantDto(
                restaurant.getId().value(),
                restaurant.getInfo().name(),
                restaurant.getInfo().logoUrl(),
                restaurant.getInfo().coverImageUrl(),
                restaurant.getInfo().contactEmail(),
                restaurant.getInfo().type(),
                priceCategoryService.calculateFor(restaurant).getSymbol(),
                AddressDto.from(restaurant.getInfo().address()),
                restaurant.isOpen(),
                restaurant.getManualOperationState(),
                convertScheduleToDto(restaurant.getWeeklySchedule())
        );
    }

    private static Map<DayOfWeek, List<TimeSlotDto>> convertScheduleToDto(WeeklySchedule schedule) {
        Map<DayOfWeek, List<TimeSlotDto>> dtoSchedule = new HashMap<>();
        var formatter = DateTimeFormatter.ofPattern("HH:mm");

        final DayOfWeek[] orderedDays = {
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY,
                DayOfWeek.SUNDAY
        };

        for (DayOfWeek day : orderedDays) {
            var dailySchedule = schedule.schedule().get(day);
            if (dailySchedule != null) {
                var timeSlots = dailySchedule.timeSlots()
                        .stream()
                        .map(ts -> new TimeSlotDto(
                                ts.open().format(formatter),
                                ts.close().format(formatter)
                        ))
                        .toList();
                dtoSchedule.put(day, timeSlots);
            }
        }
        return dtoSchedule;
    }
}
