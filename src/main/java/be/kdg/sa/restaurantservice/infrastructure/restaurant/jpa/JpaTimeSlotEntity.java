package be.kdg.sa.restaurantservice.infrastructure.restaurant.jpa;

import be.kdg.sa.restaurantservice.domain.schedule.DailySchedule;
import be.kdg.sa.restaurantservice.domain.schedule.TimeSlot;
import be.kdg.sa.restaurantservice.domain.schedule.WeeklySchedule;
import be.kdg.sa.restaurantservice.domain.schedule.WeeklyScheduleBuilder;
import jakarta.persistence.*;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table(name = "restaurant_time_slots")
public class JpaTimeSlotEntity {

    @EmbeddedId
    private JpaTimeSlotId id;

    @ManyToOne
    @MapsId("restaurantId")
    private JpaRestaurantEntity restaurant;

    @Column(nullable = false)
    private LocalTime closeTime;

    protected JpaTimeSlotEntity() {} // For JPA

    public JpaTimeSlotEntity(
            UUID restaurantId,
            DayOfWeek dayOfWeek,
            LocalTime openTime,
            LocalTime closeTime
    ) {
        this.id = new JpaTimeSlotId(dayOfWeek, openTime, restaurantId);
        this.closeTime = closeTime;
    }

    // Getters

    public DayOfWeek getDayOfWeek() {
        return this.id.getDayOfWeek();
    }

    // Setters

    public void setRestaurant(JpaRestaurantEntity restaurant) {
        this.restaurant = restaurant;
    }

    // Mapping methods

    public static List<JpaTimeSlotEntity> fromDomain(
            WeeklySchedule schedule,
            UUID restaurantId) {
        return schedule.schedule().entrySet().stream()
                .flatMap(d -> {
                    DayOfWeek dayOfWeek = d.getKey();
                    DailySchedule dailySchedule = d.getValue();
                    return dailySchedule.timeSlots().stream()
                            .map(ts -> new JpaTimeSlotEntity(
                                    restaurantId,
                                    dayOfWeek,
                                    ts.open(),
                                    ts.close()
                            ));
                })
                .toList();
    }

    public static WeeklySchedule toDomain(List<JpaTimeSlotEntity> timeSlots) {
        var builder = WeeklyScheduleBuilder.start();

        Map<DayOfWeek, List<JpaTimeSlotEntity>> groupedByDay = timeSlots.stream()
                .collect(Collectors.groupingBy(JpaTimeSlotEntity::getDayOfWeek));

        for (DayOfWeek day : DayOfWeek.values()) {
            builder.day(day);

            List<JpaTimeSlotEntity> dayTimeSlots = groupedByDay.get(day);
            if (dayTimeSlots == null || dayTimeSlots.isEmpty()) {
                builder.closed();
            } else {
                for (JpaTimeSlotEntity ts : dayTimeSlots) {
                    builder.open(
                            ts.id.getOpenTime().getHour(),
                            ts.id.getOpenTime().getMinute(),
                            ts.closeTime.getHour(),
                            ts.closeTime.getMinute()
                    );
                }
            }
        }

        return builder.build();
    }

}
