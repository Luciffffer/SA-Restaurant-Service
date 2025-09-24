package be.kdg.sa.restaurantservice.domain.restaurant.schedule;

import org.jmolecules.ddd.annotation.ValueObject;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

@ValueObject
public record DailySchedule(DayOfWeek day, List<TimeSlot> timeSlots) implements Schedulable {
    public DailySchedule(DayOfWeek day, List<TimeSlot> timeSlots) {
        if (day == null) throw new IllegalArgumentException("Day is required");

        // Validate non-overlapping intervals
        for (int i = 0; i < timeSlots.size(); i++) {
            for (int j = i + 1; j < timeSlots.size(); j++) {
                if (timeSlots.get(i).overlapsWith(timeSlots.get(j))) {
                    throw new IllegalArgumentException("Intervals cannot overlap");
                }
            }
        }

        this.day = day;
        this.timeSlots = List.copyOf(timeSlots);
    }

    public List<TimeSlot> timeSlots() {
        return Collections.unmodifiableList(timeSlots);
    }

    @Override
    public boolean isOpenAt(DayOfWeek day, LocalTime time) {
        if (this.day != day) return false;
        return timeSlots.stream().anyMatch(i -> i.isOpenAt(day, time));
    }
}
