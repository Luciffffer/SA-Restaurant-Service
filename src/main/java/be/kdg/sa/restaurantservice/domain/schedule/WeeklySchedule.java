package be.kdg.sa.restaurantservice.domain.schedule;

import lombok.Getter;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Map;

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
}
