package be.kdg.sa.restaurantservice.domain.restaurant.schedule;

import org.jmolecules.ddd.annotation.ValueObject;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@ValueObject
public record WeeklySchedule(Map<DayOfWeek, DailySchedule> schedule) implements Schedulable {
    public WeeklySchedule {
        if (schedule == null || schedule.size() != 7) {
            throw new IllegalArgumentException("Schedule must contain 7 days");
        }
        for (DayOfWeek day : DayOfWeek.values()) {
            if (!schedule.containsKey(day)) {
                throw new IllegalArgumentException("Schedule must contain all days of the week");
            }
        }
    }

    @Override
    public boolean isOpenAt(DayOfWeek day, LocalTime time) {
        DailySchedule ds = schedule.get(day);
        return ds != null && ds.isOpenAt(day, time);
    }

    public List<TimeSlot> getAllTimeSlots() {
        return schedule.values().stream()
                .flatMap(ds -> ds.timeSlots().stream())
                .toList();
    }
}
