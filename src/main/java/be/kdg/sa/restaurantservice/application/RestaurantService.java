package be.kdg.sa.restaurantservice.application;

import be.kdg.sa.restaurantservice.api.RestaurantDto;
import be.kdg.sa.restaurantservice.api.TimeSlotDto;
import be.kdg.sa.restaurantservice.domain.Address;
import be.kdg.sa.restaurantservice.domain.restaurant.Restaurant;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantId;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantInfo;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantRepository;
import be.kdg.sa.restaurantservice.domain.restaurant.schedule.WeeklySchedule;
import be.kdg.sa.restaurantservice.domain.restaurant.schedule.WeeklyScheduleBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class RestaurantService {

    private final RestaurantRepository restaurants;

    public RestaurantService(RestaurantRepository restaurants) {
        this.restaurants = restaurants;
    }

    public List<Restaurant> getAll() {
        return restaurants.findAll();
    }

    public Restaurant add(
        final RestaurantDto restaurantDto
    ) {
        var address = new Address(
            restaurantDto.address().street(),
            restaurantDto.address().number(),
            restaurantDto.address().city(),
            restaurantDto.address().postalCode(),
            restaurantDto.address().country()
        );

        var info = new RestaurantInfo.Builder()
                .setName(restaurantDto.name())
                .setContactEmail(restaurantDto.contactEmail())
                .setLogoUrl(restaurantDto.logoUrl())
                .setType(restaurantDto.type())
                .setAddress(address)
                .build();

        var schedule = convertSchedule(restaurantDto.schedule());

        final var restaurant = new Restaurant(
                RestaurantId.create(),
                info,
                schedule
        );

        restaurants.save(restaurant);
        return restaurant;
    }

    private WeeklySchedule convertSchedule(Map<DayOfWeek, List<TimeSlotDto>> schedule) {
        var builder = WeeklyScheduleBuilder.start();

        for (DayOfWeek day : DayOfWeek.values()) {
            builder.day(day);

            var timeSlots = schedule.get(day);

            if (timeSlots == null || timeSlots.isEmpty()) {
                builder.closed();
                continue;
            }

            for (TimeSlotDto timeSlotDto : timeSlots) {
                String openTime = timeSlotDto.open();
                String closeTime = timeSlotDto.close();

                int openHour = Integer.parseInt(openTime.substring(0, 2));
                int openMinute = Integer.parseInt(openTime.substring(2, 4));
                int closeHour = Integer.parseInt(closeTime.substring(0, 2));
                int closeMinute = Integer.parseInt(closeTime.substring(2, 4));

                builder.open(openHour, openMinute, closeHour, closeMinute);
            }
        }

        return builder.build();
    }
}
