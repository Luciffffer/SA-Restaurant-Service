package be.kdg.sa.restaurantservice.domain.schedule;

import lombok.Getter;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

public record DailySchedule(DayOfWeek day, List<OpeningInterval> intervals) implements Schedulable {
    public DailySchedule(DayOfWeek day, List<OpeningInterval> intervals) {
        if (day == null) throw new IllegalArgumentException("Day is required");
        if (intervals == null || intervals.isEmpty())
            throw new IllegalArgumentException("At least one interval required");

        // Validate non-overlapping intervals
        for (int i = 0; i < intervals.size(); i++) {
            for (int j = i + 1; j < intervals.size(); j++) {
                if (intervals.get(i).overlapsWith(intervals.get(j))) {
                    throw new IllegalArgumentException("Intervals cannot overlap");
                }
            }
        }

        this.day = day;
        this.intervals = List.copyOf(intervals);
    }

    public List<OpeningInterval> getIntervals() {
        return Collections.unmodifiableList(intervals);
    }

    @Override
    public boolean isOpenAt(DayOfWeek day, LocalTime time) {
        if (this.day != day) return false;
        return intervals.stream().anyMatch(i -> i.isOpenAt(day, time));
    }
}
